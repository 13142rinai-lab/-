"""ShowUI-π inference gateway.

Install the official ShowUI-π repository in this environment first.
Run: uvicorn server:app --host 127.0.0.1 --port 8000
"""
from fastapi import FastAPI, UploadFile, File, Form, HTTPException
from PIL import Image
import io, torch

app = FastAPI(title="ShowUI-π Drawing Gateway")
policy = None
preprocessor = None
postprocessor = None

@app.get("/health")
def health():
    return {"ok": True, "model_loaded": policy is not None,
            "cuda": torch.cuda.is_available()}

@app.post("/load")
def load_model():
    global policy, preprocessor, postprocessor
    if not torch.cuda.is_available():
        raise HTTPException(503, "未检测到 CUDA GPU，请在支持 CUDA 的电脑上运行。")
    try:
        from lerobot.policies.smolvla.modeling_smolvla import SmolVLAPolicy
        from lerobot.policies.factory import make_pre_post_processors
        policy = SmolVLAPolicy.from_pretrained("showlab/ShowUI-pi").to("cuda").eval()
        preprocessor, postprocessor = make_pre_post_processors(
            policy.config, "showlab/ShowUI-pi",
            preprocessor_overrides={"device_processor": {"device": "cuda"}}
        )
        return {"ok": True, "model": "showlab/ShowUI-pi"}
    except Exception as exc:
        policy = None
        raise HTTPException(500, f"模型加载失败：{type(exc).__name__}: {exc}")

@app.post("/plan")
async def plan(image: UploadFile = File(...), instruction: str = Form(...)):
    if policy is None:
        raise HTTPException(503, "模型尚未加载，请先调用 /load。")
    try:
        img = Image.open(io.BytesIO(await image.read())).convert("RGB")
    except Exception:
        raise HTTPException(400, "无法读取图片。")
    # 不猜测不同 LeRobot 版本的 action tensor 结构。
    # 需要针对锁定的官方仓库版本完成 observation/action 解码并测试。
    return {"ok": False, "status": "adapter_required",
            "image_size": list(img.size), "instruction": instruction,
            "message": "模型已加载；请先实现并验证该版本的动作解码适配器。"}
