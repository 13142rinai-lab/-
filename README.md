# ShowUI 自动绘画 Android 工程（Hybrid）

## 当前交付内容
- Android Studio / Kotlin 工程骨架。
- 用户主动启用的 Android 无障碍手势执行服务。
- Python FastAPI 推理网关。
- ShowUI-π 官方模型加载代码（CUDA 环境）。
- 构建与部署说明。

## 重要状态说明
这是**可导入 Android Studio 的源代码工程**，不是已经编译、签名并真机测试过的 APK。
尚未接通完整的 MediaProjection 屏幕捕获、图片转笔画算法、ShowUI-π 动作张量解码和端到端真机测试。后端 `/plan` 会明确返回 `adapter_required`，不会伪造 AI 坐标。因此当前交付属于工程起始版本，不应误认为已可一键自动绘画。

## 为什么需要电脑 GPU
官方示例使用 `SmolVLAPolicy.from_pretrained("showlab/ShowUI-pi").to("cuda").eval()` 以及 LeRobot 前后处理器。普通 Android 手机通常没有 CUDA 运行环境。建议在支持 NVIDIA CUDA 的电脑运行模型服务，手机与电脑连接同一可信局域网。不要将服务端口暴露到公网。

## Android 构建
1. 安装 Android Studio。
2. 打开本文件夹并等待 Gradle 同步。
3. 连接 Android 手机，按需开启开发者选项与 USB 调试。
4. Build > Build APK(s)。
5. 安装 APK；首次使用须由用户在系统无障碍设置中主动启用服务。

## 后端安装（CUDA 电脑）
```bash
cd backend
python -m venv .venv
# Windows: .venv\Scripts\activate
# Linux: source .venv/bin/activate
pip install -r requirements.txt
git clone https://github.com/showlab/showui-pi.git
cd showui-pi
pip install -e .
cd ../
uvicorn server:app --host 127.0.0.1 --port 8000
```
先在电脑本机验证 `GET /health` 和 `POST /load`。如需手机访问，需在可信局域网中配置电脑地址与防火墙规则。

## 后续工程任务
1. 接入 MediaProjection 用户授权与前台服务屏幕捕获。
2. 加入图像分割、颜色量化、路径简化与笔画预览。
3. 固定 ShowUI-π / LeRobot 版本，实现真实 action 解码。
4. 加入坐标映射、速度限制、单笔画上限、暂停和停止。
5. 测试不同分辨率、横竖屏、画布缩放与调色板。
6. 每次执行前预览轨迹并要求用户确认。

## 安全
仅在你有权操作的画布或应用中使用。屏幕捕获须通过 Android 系统授权；无障碍服务须由用户主动启用。本项目不绕过系统权限、锁屏或安全确认。
