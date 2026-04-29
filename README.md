# File Storage Service

REST API for file upload/download using MinIO (S3-compatible), with metadata in PostgreSQL and pre-signed URLs.

> Java 17 · Spring Boot 3.2 · MinIO · PostgreSQL · Docker

## Features
- Upload any file type (PDF, image, video, etc.)
- Files stored in MinIO (S3-compatible object storage)
- Metadata (name, size, type, uploader) saved in PostgreSQL
- Pre-signed download URLs (valid 1 hour)
- List files by user
- Delete files (from both MinIO and DB)
- MinIO Console UI at http://localhost:9001

## Quick start
```bash
docker-compose up --build
```
API: http://localhost:8080 · MinIO Console: http://localhost:9001 (minioadmin/minioadmin)

## Endpoints
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/files/upload | Upload file (multipart) |
| GET | /api/files/{id}/url | Get pre-signed download URL |
| GET | /api/files | List all files |
| GET | /api/files/user/{user} | Files by uploader |
| DELETE | /api/files/{id} | Delete file |

## License
MIT — Kenza Nabaghi
