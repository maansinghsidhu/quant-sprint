# QuantSprint (`quant-sprint`)

第 21 款应用（共 150 款）· 软件包 ID：`com.northfield.quantsprint`

QuantSprint 是一款零延迟的咨询心算速度训练器、百分比变动计算器以及结构化费米市场规模评估工作室，专为case面试、交易台和定量精通而设计。

## 架构与视觉标识
- **设计原型：** 瑞士金融终端（`#0066FF` 主色调，`#00B87C` 辅助色调，`#F7F8FA` 浅色表面，`#0C1117` 深色表面）。
- **排版：** Space Grotesk + JetBrains Mono（所有算术指标和计时器均启用 `tnum` 表格数字）。
- **键盘与遥测：** 自定义触觉零延迟数字键盘，带有每个问题的实时延迟迷你折线图。
- **Android 原生超能力：** Glance 2×2 主屏幕每日 60 秒冲刺小部件与启动器快捷方式。

## 核心模块
1. **无边框快节奏键盘竞技场：** Zetamac 算术、百分比变动（`Δ%`）、复合增长（`CAGR` 与 72 法则）以及涵盖 `L1` 至 `L4` 自适应难度级别的分数转百分比训练。
2. **费米规模化树状工作台：** 自上而下和自下而上的市场估算工作簿，具有自动单位代数验证和交互式因子节点图。
3. **量化实验室与 AI 教练：** 运算 × 难度延迟热力图、Gemini `2.5-flash` 行业案例提示词生成器与瓶颈教练，以及 CSV/TSV/PDF/JSON 导出。
4. **云同步与 Play Billing v8：** 可选的 Google Credential Manager 登录、租户范围的 Firebase Auth（`quant-sprint-4ftto`）+ 命名的 Cloud Firestore（`quant-sprint`），以及 Play Billing（`quantsprint_pro_monthly`、`quantsprint_pro_yearly`、`quantsprint_pro_lifetime`）。

## 隐私保证
- 零广告、零行为追踪器、零强制登录、零敏感运行时权限。
- 完整隐私政策：[PRIVACY_POLICY.md](PRIVACY_POLICY.md) · [网页政策](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint)

## 构建
```bash
./gradlew assembleDebug
```

---
© 2026 Northfield Software LTD. 保留所有权利。
