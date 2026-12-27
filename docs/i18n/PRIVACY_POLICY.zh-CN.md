# 隐私政策 — DeadheadIQ (Simplified Chinese)

**生效日期:** 2026 年 12 月 27 日  
**开发者:** Northfield Software LTD (`Maani Singh`)  
**注册企业地址:** 89 Queens Head Road, Birmingham, UK  
**联系邮箱:** maanindersinghsidhu@gmail.com  
**网页隐私政策网址:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deadhead-iq

## 1. 离线优先与无强制账号
DeadheadIQ (`com.northfield.deadheadiq`) 采用完全离线运行模式，无任何强制登录门槛。运单计算、卡车成本配置、已存报价及季度 IFTA 燃油税台账均本地存储在您设备的 Room / DataStore 存储中。

## 2. 权限与媒体处理
- **零敏感运行时权限:** DeadheadIQ 不会请求定位、相机、联系人、麦克风或广泛的存储权限。
- **文档与照片选择器:** 当您选择扫描运单 PDF 或加油收据照片时，Android 系统选择器仅授予对您所选文件的临时读取访问权限。

## 3. 可选的 Google 登录、云同步与 Gemini AI 功能 (Pro)
- **可选的 Google 登录与 Firestore 同步:** 仅当您在设置中明确选择使用 Google 登录时，DeadheadIQ 才会通过 Firebase Authentication (`deadhead-iq-6blxc`) 和 Cloud Firestore (`deadhead-iq`) 在您的多台设备间同步运单报价与 IFTA 加油记录。您可随时退出登录并继续离线使用本应用。
- **AI 运单合同与收据提取:** 仅当您点击**扫描 PDF** 或**扫描照片**（Pro 版）时，所选文档才会通过 Firebase AI Logic (`gemini-2.5-flash`) 进行处理，以提取里程、干线运费、加仑数、州代码及柴油单价。

## 4. 购买与计费
应用内订阅及永久升级购买 (`deadheadiq_pro_monthly`, `deadheadiq_pro_yearly`, `deadheadiq_pro_lifetime`) 均由 Google Play 结算系统独家处理。DeadheadIQ 不收集或存储支付卡号。

## 5. 数据导出与您的控制权
IFTA CSV 文件、会计师 PDF 报告及 JSON 备份仅在您点击“导出”时生成，并通过您选择的 Android 目标程序进行分享。您可在应用内随时删除任何已保存的运单报价或加油记录，或通过卸载应用来清除所有本地数据。

## 6. 联系我们
如对隐私有疑问或需提出数据删除请求，请联系 **maanindersinghsidhu@gmail.com**。
