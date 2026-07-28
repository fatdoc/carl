"""
Social Auto Upload HTTP Service
为芋道 SaaS 基座提供社交媒体账号登录与一键发布能力
"""
from __future__ import annotations

import asyncio
import base64
import uuid
from datetime import datetime
from pathlib import Path
from typing import Any

import uvicorn
from fastapi import BackgroundTasks, FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field

from conf import BASE_DIR
from sau_cli import (
    DouyinVideoUploadRequest,
    KuaishouVideoUploadRequest,
    TencentVideoUploadRequest,
    XiaohongshuVideoUploadRequest,
    check_bilibili_account,
    check_douyin_account,
    check_kuaishou_account,
    check_tencent_account,
    check_xiaohongshu_account,
    check_youtube_account,
    login_bilibili_account,
    login_douyin_account,
    login_kuaishou_account,
    login_tencent_account,
    login_xiaohongshu_account,
    login_youtube_account,
    parse_schedule,
    parse_tags,
    resolve_account_file,
    upload_kuaishou_video,
    upload_tencent_video,
    upload_video,
    upload_xiaohongshu_video,
)

app = FastAPI(title="Social Auto Upload Service", version="1.0.0")
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

SUPPORTED_PLATFORMS = {"douyin", "kuaishou", "xiaohongshu", "bilibili", "tencent", "youtube"}

LOGIN_HANDLERS = {
    "douyin": login_douyin_account,
    "kuaishou": login_kuaishou_account,
    "xiaohongshu": login_xiaohongshu_account,
    "bilibili": login_bilibili_account,
    "tencent": login_tencent_account,
    "youtube": login_youtube_account,
}

CHECK_HANDLERS = {
    "douyin": check_douyin_account,
    "kuaishou": check_kuaishou_account,
    "xiaohongshu": check_xiaohongshu_account,
    "bilibili": check_bilibili_account,
    "tencent": check_tencent_account,
    "youtube": check_youtube_account,
}

# 登录会话 & 发布任务（内存存储，生产环境可换 Redis）
login_sessions: dict[str, dict[str, Any]] = {}
publish_jobs: dict[str, dict[str, Any]] = {}


class ApiResponse(BaseModel):
    code: int = 0
    data: Any = None
    msg: str = "success"


class LoginRequest(BaseModel):
    platform: str
    account_name: str
    headless: bool = True


class CheckRequest(BaseModel):
    platform: str
    account_name: str


class PublishVideoRequest(BaseModel):
    platform: str
    account_name: str
    video_path: str
    title: str
    description: str = ""
    tags: str = ""
    schedule: str | None = None
    headless: bool = True


def ok(data: Any = None, msg: str = "success") -> dict:
    return {"code": 0, "data": data, "msg": msg}


def fail(msg: str, code: int = 500) -> dict:
    return {"code": code, "data": None, "msg": msg}


def validate_platform(platform: str) -> str:
    platform = platform.lower().strip()
    if platform not in SUPPORTED_PLATFORMS:
        raise HTTPException(status_code=400, detail=f"不支持的平台: {platform}")
    return platform


def read_qrcode_base64(qrcode_info: dict | None) -> str | None:
    if not qrcode_info:
        return None
    data_url = qrcode_info.get("image_data_url")
    if data_url:
        return data_url
    image_path = qrcode_info.get("image_path")
    if image_path and Path(image_path).exists():
        content = Path(image_path).read_bytes()
        return f"data:image/png;base64,{base64.b64encode(content).decode()}"
    return None


async def run_login_task(session_id: str, platform: str, account_name: str, headless: bool):
    session = login_sessions[session_id]
    try:
        handler = LOGIN_HANDLERS[platform]
        kwargs: dict[str, Any] = {"account_name": account_name}
        if platform != "bilibili":
            kwargs["headless"] = headless
        if platform == "youtube":
            kwargs["headless"] = False

        result = await handler(**kwargs)
        session["status"] = "success" if result.get("success") else "failed"
        session["message"] = result.get("message", "")
        session["qrcode_data_url"] = read_qrcode_base64(result.get("qrcode"))
    except Exception as exc:
        session["status"] = "failed"
        session["message"] = str(exc)


async def run_publish_task(job_id: str, req: PublishVideoRequest):
    job = publish_jobs[job_id]
    job["status"] = "running"
    try:
        platform = req.platform.lower()
        video_file = Path(req.video_path)
        if not video_file.exists():
            raise FileNotFoundError(f"视频文件不存在: {req.video_path}")

        publish_date = parse_schedule(req.schedule)
        tags = parse_tags(req.tags)

        if platform == "douyin":
            await upload_video(
                DouyinVideoUploadRequest(
                    account_name=req.account_name,
                    video_file=video_file,
                    title=req.title,
                    description=req.description,
                    tags=tags,
                    publish_date=publish_date,
                    headless=req.headless,
                )
            )
        elif platform == "kuaishou":
            await upload_kuaishou_video(
                KuaishouVideoUploadRequest(
                    account_name=req.account_name,
                    video_file=video_file,
                    title=req.title,
                    description=req.description,
                    tags=tags,
                    publish_date=publish_date,
                    headless=req.headless,
                )
            )
        elif platform == "xiaohongshu":
            await upload_xiaohongshu_video(
                XiaohongshuVideoUploadRequest(
                    account_name=req.account_name,
                    video_file=video_file,
                    title=req.title,
                    description=req.description,
                    tags=tags,
                    publish_date=publish_date,
                    headless=req.headless,
                )
            )
        elif platform == "tencent":
            await upload_tencent_video(
                TencentVideoUploadRequest(
                    account_name=req.account_name,
                    video_file=video_file,
                    title=req.title,
                    description=req.description,
                    tags=tags,
                    publish_date=publish_date,
                    headless=req.headless,
                )
            )
        else:
            raise ValueError(f"平台 {platform} 暂不支持视频发布（请使用 CLI）")

        job["status"] = "success"
        job["message"] = "发布成功"
        job["finished_at"] = datetime.now().isoformat()
    except Exception as exc:
        job["status"] = "failed"
        job["message"] = str(exc)
        job["finished_at"] = datetime.now().isoformat()


@app.get("/health")
async def health():
    return ok({"status": "up", "platforms": sorted(SUPPORTED_PLATFORMS)})


@app.get("/api/platforms")
async def list_platforms():
    return ok(sorted(SUPPORTED_PLATFORMS))


@app.post("/api/account/login")
async def start_login(req: LoginRequest, background_tasks: BackgroundTasks):
    platform = validate_platform(req.platform)
    session_id = str(uuid.uuid4())
    login_sessions[session_id] = {
        "session_id": session_id,
        "platform": platform,
        "account_name": req.account_name,
        "status": "pending",
        "message": "正在启动浏览器登录...",
        "qrcode_data_url": None,
        "created_at": datetime.now().isoformat(),
    }
    background_tasks.add_task(run_login_task, session_id, platform, req.account_name, req.headless)
    return ok({"session_id": session_id, "status": "pending"})


@app.get("/api/account/login/{session_id}")
async def get_login_status(session_id: str):
    session = login_sessions.get(session_id)
    if not session:
        raise HTTPException(status_code=404, detail="登录会话不存在")
    return ok(session)


@app.post("/api/account/check")
async def check_account(req: CheckRequest):
    platform = validate_platform(req.platform)
    handler = CHECK_HANDLERS[platform]
    valid = await handler(req.account_name)
    account_file = resolve_account_file(platform, req.account_name)
    return ok({
        "valid": valid,
        "account_file": str(account_file),
        "exists": account_file.exists(),
    })


@app.post("/api/publish/video")
async def publish_video(req: PublishVideoRequest, background_tasks: BackgroundTasks):
    platform = validate_platform(req.platform)
    if platform in {"bilibili", "youtube"}:
        return fail(f"平台 {platform} 请通过 CLI 发布，HTTP 接口暂未接入", 400)

    job_id = str(uuid.uuid4())
    publish_jobs[job_id] = {
        "job_id": job_id,
        "platform": platform,
        "account_name": req.account_name,
        "title": req.title,
        "status": "pending",
        "message": "任务已创建",
        "created_at": datetime.now().isoformat(),
        "finished_at": None,
    }
    background_tasks.add_task(run_publish_task, job_id, req)
    return ok({"job_id": job_id, "status": "pending"})


@app.get("/api/publish/job/{job_id}")
async def get_publish_job(job_id: str):
    job = publish_jobs.get(job_id)
    if not job:
        raise HTTPException(status_code=404, detail="发布任务不存在")
    return ok(job)


@app.post("/api/files/upload")
async def upload_file_info():
    """文件由 Java 基座上传后传入本地路径，此接口仅作占位说明"""
    return ok({"hint": "请通过芋道 /admin-api/infra/file/upload 上传文件，再将返回路径传给发布接口"})


if __name__ == "__main__":
    upload_dir = BASE_DIR / "videoFile"
    upload_dir.mkdir(exist_ok=True)
    uvicorn.run("sau_service.main:app", host="0.0.0.0", port=5410, reload=False)
