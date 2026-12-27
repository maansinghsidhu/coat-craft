# 隐私政策 — CoatCraft

**生效日期：** 2026年12月27日  
**开发者：** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**软件包 ID：** `com.northfield.coatcraft`

## 1. 本地优先的隐私保护
CoatCraft 在 100% 离线状态下运行，无需注册账号。您的油漆库存、已校准的色卡 HEX、分层配方以及军队小队数量均通过 Android Room 和 DataStore 本地存储在您的设备上。

## 2. 可选的云端同步与 Google 登录 (专业版)
如果您选择在工作台设置中登录 Google 账号，CoatCraft 将使用 Google Credential Manager 和隔离租户的 Firebase Authentication (`fleet-03-maani` / `coat-craft-mu7s7`)，仅用于将您的备份与您的账号 ID 关联，并将工作台记录存储在 Cloud Firestore (`coat-craft`) 中。您可以随时登出或停止同步。

## 3. 可选的相机与 Gemini AI 顾问 (专业版)
CoatCraft 仅在您点击可选的 Gemini 2.5 Flash 油漆顾问中的**拍摄照片**以分析漆架或微缩模型参考照片时，才会请求 `android.permission.CAMERA` 权限。照片仅在您的明确操作下处理，绝不会在后台收集或用于广告。

## 4. Google Play Billing (谷歌应用内计费)
订阅和一次性专业版买断均由 Google Play Billing 安全处理。Northfield Software LTD 不会收集或存储支付卡号。

## 5. 联系方式与数据删除
如需请求删除可选的云同步记录或咨询隐私相关问题，请联系 **maanindersinghsidhu@gmail.com** (`Northfield Software LTD, 89 Queens Head Road, Birmingham, UK`)。
