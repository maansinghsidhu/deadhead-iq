# DeadheadIQ — 货运每英里收入 (RPM) 计算器与 IFTA 派车终端 (Simplified Chinese)

**在承接运单之前，准确掌握真实的空驶 RPM（全包 RPM）。**

DeadheadIQ (`com.northfield.deadheadiq`) 是一款专为独立卡车司机（Owner-Operator）、热shot货运司机和轿运车司机打造的离线优先运单利润计算器、货代议价求解器及季度 IFTA 燃油税台账应用。

## 亮点特色

- **真实全包 RPM &amp; 空驶引擎：** 离线计算净利润、保本点 CPM、有效全包 RPM、油耗、每日固定开销、保理费、装卸费及过路费，无任何强制登录墙。
- **互动利润仪表盘 (`Canvas`：** 动态分段弧形利润仪表盘，对比保本 CPM 与报价全包 RPM，并提供可拖动的货代议价指针。
- **季度 IFTA 分州税收台账：** 跟踪各州里程与柴油加油记录，内置 IFTA 税率差额计算及格式规范的 CSV 导出功能。
- **主屏幕速览小组件：** 显示滚动 7 天全包 RPM、保本 CPM 底线及一键 `+ 记录加油站` 快捷方式。
- **Pro 版 (Google Play Billing v8)：** Gemini 2.5 Flash 运单合同与柴油收据多模态 OCR 解析器、会计师专用季度 IFTA &amp; 损益 PDF + CSV 综合报告、无限多年度专线盈利分析、自定义卡车 CPM 预设以及可选的 Google 登录 + Firestore 云端同步。

## 构建与验证 (CI / 本地)

```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleRelease
```

## 隐私与开源许可

- **零敏感运行时权限** — 仅使用 Android 系统照片/文档选择器。
- **隐私政策:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#deadhead-iq
- **开源许可:** Apache-2.0 (`LICENSE`)
