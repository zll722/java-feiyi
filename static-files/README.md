# 静态文件存储目录

本目录用于存放项目的所有静态资源文件，作为统一的文件存储根目录。

## 目录结构

```
static-files/
├── upload/          ← 用户上传的文件（头像、项目图片、传承人照片等）
├── docs/            ← 项目相关文档（需求文档、设计文档、开题报告等）
└── videos/          ← 项目相关视频（演示视频、非遗展示视频等）
```

## 配置说明

后端 `application.yml` 中配置了：
```yaml
ich:
  upload:
    base-path: D:/bishe/java-非遗/static-files/upload
    base-url: http://localhost:8080/files
```

上传的文件通过 Spring Boot 静态资源映射以 `http://localhost:8080/files/` 前缀对外提供访问。

## 注意事项

- `.gitkeep` 文件仅用于保持目录结构，无实际内容
- 上传的文件不提交到 Git（已在 `.gitignore` 中排除 `static-files/upload/*`）
