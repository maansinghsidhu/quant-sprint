# 隐私政策 — QuantSprint

**生效日期：** 2026 年 12 月 27 日  
**发布者：** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**规范政策 URL：** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quant-sprint

## 1. 离线优先与零追踪架构
QuantSprint (`com.northfield.quantsprint`) 旨在作为一个离线优先的定量训练工作室。所有冲刺会话、自适应难度分段、费米市场规模估算树以及仪器偏好均使用 Android Room 和 Preferences DataStore 本地存储在您的设备上。

- **无第三方广告网络：** QuantSprint 不展示任何广告，且不包含任何第三方广告 SDK 或行为分析追踪器。
- **零敏感权限：** QuantSprint 不请求任何位置、相机、联系人、麦克风或存储运行时权限。

## 2. 可选云同步（Pro 层级）
云同步完全可选且默认禁用：
- 如果您选择在设置中使用 Google Credential Manager 登录，身份验证将通过 Firebase Authentication（`tenantId: quant-sprint-4ftto`）进行处理，并严格同步到 Cloud Firestore（`quant-sprint` 数据库）中您的所有者范围文档中。
- 您可以随时退出登录，核心离线训练和费米树在没有账户的情况下仍可继续运行。

## 3. Gemini AI 案例与瓶颈教练（Pro 层级）
当您在 Quant Lab 中明确点击**生成案例提示词**或**诊断瓶颈**时：
- **行业案例生成器：** 仅将您输入的行业标签发送至 Firebase AI Logic（`gemini-2.5-flash`）。
- **瓶颈诊断教练：** 仅发送匿名聚合性能遥测数据（模式、分数、毫秒级平均延迟、最弱操作桶），不包含任何个人标识符。

## 4. Google Play Billing
应用内订阅和终身解锁（`quantsprint_pro_monthly`、`quantsprint_pro_yearly`、`quantsprint_pro_lifetime`）均通过 Google Play Billing 独家处理。Northfield Software LTD 绝不会接收或存储您的支付卡详细信息。

## 5. 数据导出与联系方式
您可以随时通过 CSV、TSV、PDF 或 JSON 导出或备份您的本地训练历史记录和费米树。如有隐私问题或账户数据删除请求，请联系 **maanindersinghsidhu@gmail.com**。
