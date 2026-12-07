## 团队通用规范

- 新增业务功能前，明确用户场景、业务规则和可验证的验收标准。设计文档放在 `docs/design/`，Story 放在 `docs/scrum/story/`。
- 修改业务规则、接口或数据模型时，同步更新受影响的设计和测试。交付时写明验证结果。
- 局部配置使用 `.yml`。凭据、令牌和环境专属地址通过环境变量或部署平台注入，勿提交到 Git。
- Codex 从 `.agents/skills` 发现项目技能，Claude Code 从 `.claude/skills` 发现。需要设计、拆分 Story 或验证时，按 [GUIDE.md](GUIDE.md) 使用相应技能。工程命令以本项目规范为准。
