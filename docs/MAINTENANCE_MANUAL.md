# 韦编 · 论语译注 Android 运维手册

## 2026-08-30 v1.1.3 owner-waived 正式发布

owner 明确指示不再执行实体装置测试并直接发布。v1.1.3 / code 5 已成为
Direct public authority；此授权只豁免实机／App acceptance，不得表述为这些门
已经通过。本轮没有连接、安装或修改任何手机，LE2120 继续排除。

- tag/source：`v1.1.3` → `abb140e23fa3eae5b532d03f86389e8d4992e2fd`
- Direct APK：2,819,955 bytes；SHA-256
  `9a1d67ef5ce0f43c9a8ed423c72c30cc8742f21123ebdca5399c5dd671ea2933`
- package/signer：`net.bdfz.weibian.direct`；certificate SHA-256
  `a40f3956296d09ca2c6d8c3ec23f4f1d5470cb8ca6a5d4a69a9f19eb39941282`
- immutable：
  `https://img.bdfz.net/apps/weibian-android/releases/v1.1.3/9a1d67ef/weibian-1.1.3.apk`
- `release.json`：528 bytes；SHA-256
  `530ca9603627e529d9e70187cf1a14794012f759fa0e7679fbf847f62719f348`
- GitHub Release、R2 immutable、bare `latest.apk` 和 pointer-last
  `latest.json` 均已按 bytes/hash/size 读回；两个 mutable URL 只做精确 URL
  cache purge。
- landing Worker：deployment `52dc0a92-a906-4c67-a909-63da1992bed7`，version
  `8e4a53a2-a79f-4989-9f6e-287724553386@100%`；立即回退
  `0b5f49e2-8ee3-4be3-98da-2d93ab0244ae@100%`。

App pointer 回退必须先恢复 v1.1.2 `latest.apk`、精确 purge 并公开读回，再恢复
v1.1.2 `latest.json`、精确 purge 并公开读回；immutable v1.1.3 与 GitHub
Release 保留作审计证据。

## 2026-08-30 v1.1.3 发布阻断（已由 owner 后续授权 supersede）

本轮从 `main` `4a9c6ed97ab4a40db3629a6f913515ad61c72b3f` clean build 的
v1.1.3 / code 5 签名候选通过双渠道 unit/lint/release build、包名、签名连续性、
release metadata guard，以及 Worker、User Center、Pulse、R2、GitHub 的只读基线。
Direct 候选为 2,819,956 bytes，SHA-256
`80a8f38570883f2ca0a64d96684ca7c08491cd2680849f2f30fed3f2c1aa7c17`；它没有
上传、发布或保留为 release authority。

选定门机 IN2020 未出现在 ADB，历史无线端点也不可路由，因此没有安装 App、
没有改变任何手机设置、没有触碰 LE2120，也没有形成 code4→code5 原位升级、
canonical 身份、反馈／更新／资料／outbox、expanded-layout、scoped logs 或设置
恢复证据。发布依 pointer-last fail closed：公开 v1.1.2、GitHub Release、R2
immutable／alias、landing 和 `latest.json` 均未改变。下一轮须先以 hardware
serial `6393cccf` 重新识别 IN2020，再重新 build 并完整重跑所有门；不得把本轮
非装置结果或临时候选当成实机／发布验收。

Status: `production-supported`
Current Direct R2 release: v1.1.3 / versionCode 5
Historical evidence: v1.0.0 / code 1 public；v1.1.1 / code 3 immutable staging
Verified release checkpoint: `abb140e23fa3eae5b532d03f86389e8d4992e2fd`
CI: v1.1.3 physical acceptance explicitly waived; existing source-scope jobs remain non-authoritative for this release
Last production-supported closeout verification: 2026-08-30
Source: `/Users/ylsuen/CF/lunyu-yizhu-android`

这是本项目开发、发布、值守、故障处理和交接的项目级事实入口。以下到本节
结束是 v1.1.2/code4 的历史实机 closeout，不是 v1.1.3 实体验收：IN2020 已完成 final code4
updater 与资料／Session、榜单、反馈、offline/recovery、rotation/multi-window、
AI／注释、current-update、single-package 与 sw753dp／200% font
expanded-layout，设备设置已恢复。按 2026-07-30 新单机政策，IN2020 是
选定门机且同机平板效果门已通过。LE2120 的部分证据只作历史保留，owner
叫停后不得触碰，也不再是必要门。IN2020 已以 disposable Android
user/profile 完成 data-safe
clean-profile，并用本机 env canonical 账号完成登录／同步／登出／重启读回；
另一个 disposable user 的 active 内容只损坏 byte 0 后，exact code4 冷启
已把 previous 恢复为原 SHA，UI 与 scoped logs 通过。两次临时 user、测试
package、设备暂存、credential-bearing 文件和正式签名测试产物均已移除。
GitHub v1.1.2 与 R2 bytes 一致；当时 production deployment `3f5d9c74…`
现由 `1ce95b1a…@100%` 承载 v1.1.2 landing，`e16da332…` 是 exact rollback。
当前 Direct lifecycle 为 `production-supported`。

本次 legacy closeout 由 owner 明确指定已安装的 byte-exact code3 作为 code4
实体原位升级基线；code3 从未因此成为 public accepted release。该规则是
code4 当时的发布门；当前 baseline 已是 code5，未来 release 默认从 code5
重跑发布标准，除非 owner 对该次 release 另作明确范围豁免。另保留历史治理顺序
偏差：v1.1.2 mutable pointer／GitHub Release 早于当时全部实体门关闭，
landing/lifecycle 直到 2026-07-30 全部硬门通过后才提升；未来不得照此顺序
先移动 pointer。

## 0. 必读顺序与状态用词

每次工作依序阅读：

1. `/Users/ylsuen/CF/AGENTS.md`
2. `runbooks/bdfz_project_matrix_and_interdependencies.md`
3. `runbooks/bdfz_android_app_fleet_operations.md`
4. `runbooks/bdfz_native_app_development_standard.md`
5. `runbooks/bdfz_android_app_update_standard.md`
6. `runbooks/bdfz_backend_operations.md`
7. `runbooks/bdfz_unified_user_system.md`
8. 本仓库 `AGENTS.md`
9. `README.md`
10. `docs/ARCHITECTURE.md`
11. 本手册
12. `docs/DEPLOYMENT.md`
13. `docs/VERIFICATION_STANDARD.md`
14. `docs/SECURITY_REVIEW.md`

允许的当前表述：

- “v1.1.3 / code 5 Direct R2 release 已按 pointer-last 上线”
- “v1.1.2 及更早版本是历史 release／rollback 证据”
- “Direct/Play 共用 `net.bdfz.weibian.direct` 与同一 signing lineage”
- “Worker 排行榜、内容不可变路由和差量契约已上线”
- “GitHub v1.1.3 Release、R2、bare alias 與 pointer bytes 一致；production landing 已 100%”
- “v1.1.3 的 physical-device／App acceptance 由 owner 豁免且未验证；
  IN2020／LE2120 只保留 v1.1.2 的历史证据”
- “IN2020 的 disposable-user clean-profile 与本机 env canonical
  登录／同步／登出／重启读回已通过；User Center 无 token denylist，
  此证据不称为 server-side revoke”
- “User Center v242 已 100% live；v240 是 exact feedback rollback”
- “canonical portal `i.rdfzer.com` 返回 200”
- “Companion disposition 是 `not-applicable`，没有 Weibian WebView”
- “physical active-corrupt → previous 已在 IN2020 disposable user 通过并清理”
- “当前 Direct lifecycle 为 `production-supported`”
- “legacy old-client AI lane 仍在原期限结束，没有因发布延长”

禁止的当前表述：

- “production-ready”
- “全部验收完成”
- “五面登记的 source authority 全部 clean/reconciled”
- “差异内容版本已完成线上导入与回滚”
- “v1.0.0 或 v1.1.1 仍是 current Direct pointer”
- “全部应用内自更新状态已验证”
- “v1.1.3 实机门已通过”

## 1. App identity record

| 字段 | 当前值 |
|---|---|
| 产品名 | 韦编 · 论语译注 |
| fleetId / appKey | `weibian-android` |
| source path | `/Users/ylsuen/CF/lunyu-yizhu-android` |
| GitHub | `https://github.com/ieduer/weibian-android`（public） |
| default branch | `main` |
| v1.0.0 source/tag | `6512b57f0148e51b98452d166ce75c139ff68855` / `v1.0.0` |
| siteKey | `weibian` |
| Kotlin namespace | `net.bdfz.weibian`（不是安装身份） |
| Direct package | `net.bdfz.weibian.direct` |
| Play package | `net.bdfz.weibian.direct`（与 Direct 同一安装身份／签名 lineage） |
| Direct update | enabled；v1.1.3/code5 `latest.json` 已 pointer-last 上线；本 release 的实体 updater／current-state 验收由 owner 明确豁免，未执行 |
| Play update | disabled；商店流程未验收 |
| public host | `weibian.bdfz.net` |
| Worker | `weibian-content` |
| APK R2 prefix | `blog-images` / `apps/weibian-android/` |
| content R2 prefix | `blog-images` / `apps/weibian-content/` |
| update manifest | `https://img.bdfz.net/apps/weibian-android/latest.json` |
| immutable APK | `https://img.bdfz.net/apps/weibian-android/releases/v1.1.3/9a1d67ef/weibian-1.1.3.apk` |
| Direct APK SHA-256 / size | `9a1d67ef5ce0f43c9a8ed423c72c30cc8742f21123ebdca5399c5dd671ea2933` / 2,819,955 bytes |
| Play APK SHA-256 / size | `fc3b5972c9aa214d41ae3df3227ddb80735456008436437416c1594e862af2d1` / 2,819,954 bytes |
| Play AAB SHA-256 / size | `6a37903152ede8c5a9b4f9d547af99454cb75d501f19e3b96491969131b132a4` / 4,988,101 bytes |
| signer certificate SHA-256 | `a40f3956296d09ca2c6d8c3ec23f4f1d5470cb8ca6a5d4a69a9f19eb39941282` |
| historical candidate source | v1.1.1 / code 3 release checkpoint `e623e370…59e20471` |
| historical candidate APK | immutable staged；`…/v1.1.1/de47da19/weibian-1.1.1.apk`；SHA-256 `de47da19…8da67`；2,738,032 bytes；不得升格为 current／accepted |
| current release source | v1.1.2 / code 4；`e65dc572af19ed99cf520d52aa01de72508680a9` |
| signing authority | `/Users/ylsuen/.android/weibian-release.env` |
| local data class | Room schema 2；按 owner binding 隔离的学习记录与终态隔离 outbox，不可再生 |
| central data class | `student_owned`；User Center progress/feedback；榜单 Worker D1 保存假名化核验作答事件 |
| content schema | `lunyu-content-v1`, schemaVersion 1 |
| content version | `fc68413c7b70da0e` |
| lifecycle | `production-supported` |

这些键不得与 `lunyu`、`lunyu-battle`、`lunyu-battle-android`、
`recite-android` 或其他 App 混用。

### 当前发布证据

- Worker current version:
  `1ce95b1a-e05c-4203-b082-324d6758aca5`（100%）
- Worker production deployment:
  `3f5d9c74-593a-422b-8cbb-94ec31126b20`
- Immediate Worker rollback:
  `e16da332-cbb5-46fd-82c8-ae7a6d4c69c0`
- Historical previous Worker version:
  `32f8dd97-9d50-49e1-a0cf-9f1277dd0c92`
- GitHub Release:
  `https://github.com/ieduer/weibian-android/releases/tag/v1.1.2`；
  target `e65dc572af19ed99cf520d52aa01de72508680a9`；APK SHA-256
  `956810c9…e15c3`；`release.json` SHA-256 `0c8e317d…0b67e`
- current code4 release checkpoint / CI:
  `e65dc572af19ed99cf520d52aa01de72508680a9` /
  `https://github.com/ieduer/weibian-android/actions/runs/30516534134`
  （success）
- historical v1.1.1 release checkpoint / CI:
  `e623e370a60bff33609e8bf5ad2748f559e20471` /
  `https://github.com/ieduer/weibian-android/actions/runs/30466463323`
  （success）
- historical v1.1.1 immutable staging:
  `https://img.bdfz.net/apps/weibian-android/releases/v1.1.1/de47da19/weibian-1.1.1.apk`
  与同目录 `release.json` 已公开逐字节验证；当时 GitHub Release、landing 与
  `latest.json` 尚未切换。metadata 为 625 bytes，SHA-256
  `9cfdb82006787800cc1612d8232257191815b7c3d06b33537695ccd946df4275`
- User Center registry:
  v242 `ec273922-1ec4-442b-8c84-9a5e2f7fcdf5` 100% live；exact feedback
  rollback v240 `96b9db71-a595-4ae3-a557-288b49bffd2f`
- Pulse:
  `weibian.bdfz.net`, source `worker_analytics`, status `tracked`
- canonical portal:
  `https://i.rdfzer.com`（200）
- Companion:
  `not-applicable`；无 Weibian WebView service

公开 v1.1.2 `latest.json`、`latest.apk` 与 immutable APK 已按 pointer-last
上线并完成 public byte readback；GitHub Release bytes 一致。landing commit
`4829b5b…` 已通过 CI run `30524470369`；Worker `1ce95b1a…` 已在 deployment
`3f5d9c74…` 承载 100% 普通流量并显示 v1.1.2 内容寻址下载链接。
v1.0.0 pointer 修正与 v1.1.1 staging 仅保留为 historical evidence。

版本 ID 是回滚锚，不代表内容、客户端和数据门全部通过。操作前重新读取
Wrangler/GitHub/R2；不得把本节旧值直接当作当前事实。

## 2. 产品和仓库边界

本项目独占：

- Android client、Room schema、App UI、构建、签名、release metadata；
- `weibian-content` Worker；
- `weibian.bdfz.net`；
- R2 `apps/weibian-android/` 与 `apps/weibian-content/`；
- GitHub `ieduer/weibian-android`。

本项目只读依赖：

| 路径/产品 | 用途 | 本项目能否写 |
|---|---|---|
| `CF/lunyu/data/dialogues.json` | 512 章正文、译文、注释来源 | 否 |
| `CF/lunyu-battle/src/data/` | 215 题、概念、人物 | 否 |
| `CF/gaokao/data/all.json` | 既有高考索引 | 否 |
| `CF/gks/data/papers/` | 真题材料 | 否 |
| `my.bdfz.net` | 身份、进度、反馈 | 只调用版本化 API |
| `apis.bdfz.net` | AI 讲解/批改 | 只调用共享契约 |
| `pulse.bdfz.net` | 运行监控和 aggregate | 只读验证；不从 APK 直写 |

禁止在本项目任务中顺手改上述语料或共享 hub。上游确需修复时另开 task，
明确 source owner、同源 Web/App disposition、fan-out、备份和回滚。

## 3. 架构和数据所有权

### 3.1 内容

- APK 内置 `assets/content.json`，保证离线首次使用。
- Worker manifest 提供 version/hash/size/counts/deltas；内容寻址 bundle/delta
  存在 R2，由 `content-releases.js` 白名单映射，旧版本跨 Worker 部署可回读。
- 内容与用户学习记录分离；内容包可再生，学习记录不可再生。
- 客户端以 `active/staged/previous` 三槽和原子重命名发布下载内容；启动只读取
  完整的 active，失败时保留 previous。
- `weibian-content-delta-v1` 支持同一内容 schema 内的前缀/后缀差量；
  base/hash/size 任一不符即安全回落完整 bundle。当前线上内容与 v1.0.0
  内容 hash 相同，因此 manifest 的 `deltas` 为空；真实差异版本导入/回滚仍是
  下一次内容变更的发布门。

### 3.2 学习记录

Room `weibian-learning.db` 保存：

- 按 `ownerBinding` 隔离的 chapter progress、task attempts、daily stats 与
  gaokao attempts；
- User Center progress sync queue；
- authenticated authored-task verified-answer outbox；
- 无法重试的终态项目及其不含敏感 payload 的隔离原因。

v1 → v2 迁移把旧版未分区记录放入 `legacy-local-v1`，不会自动归给随后登录的
账号；用户必须在 App 中明确选择导入。访客使用 `guest-v1`，账号 owner binding
由规范 slug 单向派生，原始 slug 不写进学习表。反馈另存于
`weibian-feedback-outbox.db` schema 2，payload 由 Android Keystore 加密，
并以稳定 mutation id、owner binding 和 delivery state 管理。

禁止 `fallbackToDestructiveMigration`。任何 schema 变更必须：

1. 导出新 schema；
2. 写显式 Migration；
3. 用真实上一版数据库跑升级；
4. 验证 force-stop/重启；
5. 验证登录、outbox 和内容版本；
6. 记录不可逆点与恢复路径。

### 3.3 身份与同步

当前客户端直接向 User Center `/api/login` 提交 username/password，一次登录
后只保存 Android Keystore 加密的 session Cookie。密码不落盘。

这条路径已由 `docs/IDENTITY_ADR.md` 明确接受为 v1.1 direct channel 的有限
一方适配器，并通过单次真实账号读写金丝雀。User Center 提供独立 App
handoff 后必须迁移；不得复用 Companion client 或退回 WebView 主界面。

**2026-12-01 补记（源码已实现，尚未发布，未做实体手机验收）**：User Center 已提供
独立 client `weibian-android` 的浏览器 handoff。源码中账号卡片的主入口改为
「用论坛账号登录」：Custom Tab 打开
`/api/native/app/authorize`，经 App Link
`https://my.bdfz.net/native/weibian/callback` 回到 App，再向
`/api/session/native-exchange` 用一次性代码（90 秒、单次）换取会话，之后与密码登录
走同一段 `/api/me` 确认、加密存储与同步。上面的密码路径保留为次入口，供已有账号的
同学使用；2026-12-01 起 User Center 不再因第一次希悦密码登录而建立账号。
待完成的登录尝试与会话存在同一个加密偏好文件里，十分钟过期，不进备份。
随该变更发布的版本须在选定门机上补做：App Link 已验证（Android 12 及以上可用 `pm get-app-links`）、
浏览器往返登录、进程被回收后的冷启回跳、取消与超时提示、无 Custom Tab 时的回落，
以及密码登录回归。契约与条件见 ADR 的同日补记。

进度读取使用 `GET /api/progress?site=weibian`，写入请求体使用
`siteKey=weibian`。两者字段不同是当前共享契约；写成 `site` 会 400。

outbox payload 携带 `schemaVersion`、稳定的 `clientMutationId`、platform、
App version、content version 和 source marker；同一队列项重试保持同一
mutation id。服务端仍以 `siteKey + itemKey` 的幂等 PUT 为权威写入契约。

### 3.4 段位与排行榜

“修为/段位/每日任务”保留本机即时体验，与线上榜单分开命名和显示。App 只
向 `weibian-content` 提交 event id、当前 content version、canonical task、
chapter 和所选答案；不能提交正确性、积分、时间、用户或总分。Worker 通过
User Center service binding 只验证身份，再从精确 allowlist 内容对象核验题目
与答案，冻结每个假名用户／题目的服务端首次记录结果。

D1 `weibian_answer_events_v2` 保存 HMAC 假名、题目／内容语义身份、所选答案、
服务端派生的正确性／积分、接收时间与北京时间接收日，不保存账号、姓名、
Cookie、密码或自由文本。每日榜按服务端接收／核验的北京时间日期，总榜按
核验答对数；这不是本机“修为/段位”，也不是正式成绩。产品评分角色固定为
`process-only/non-scoring`：本机修为、段位和服务端核验学习榜均不计入用户中心
六维 A—F 分数或 A+ 门槛。不得把该榜单或客户端进度直接升级为正式成长证据。

### 3.5 内容权利

public Git 已通过 `.gitignore` 排除生成的译注语料，GitHub source tree 不含
`content.json`。但公开 APK 和无鉴权 Worker bundle 实际会分发译文/注释。

owner 已于 2026-07-29 明确确认本项目取得公开发布授权，项目级收据和来源、
分发面、撤回流程记录在 `docs/CONTENT_RIGHTS_RECEIPT.md`。新内容、来源或
授权范围变化仍须重新复核，不能把本次确认泛化到其他项目。

## 4. 配置与 secret 名称

### App build

唯一 signing authority：

```text
/Users/ylsuen/.android/weibian-release.env
```

release 必须只从该文件载入：

- `WEIBIAN_ANDROID_KEYSTORE_PATH`
- `WEIBIAN_ANDROID_KEYSTORE_PASSWORD`
- `WEIBIAN_ANDROID_KEY_ALIAS`
- `WEIBIAN_ANDROID_KEY_PASSWORD`

四项缺失时 Gradle 只可生成未签名候选，不能进入发布；不得 fallback 到其他
App 的通用 signing 文件、变量或 keystore。正式 release 必须使用 `set -e`、
`--no-daemon`、clean build，并以 `apksigner verify` 拒收任何 unsigned 输出；
完整命令以 `docs/DEPLOYMENT.md` 为准。正式发布同时必须核对既有 signer
certificate。

### Cloudflare

- `CLOUDFLARE_API_TOKEN`
- `CLOUDFLARE_ACCOUNT_ID`
- Worker secret `RANKING_PEPPER`

排行榜 D1 为 `weibian-rankings`，Worker 通过 `USER_CENTER` service binding
只验证身份，并从 exact R2 content allowlist 核验作答。不得在 APK、Worker
source、报告、命令行参数或 Git 中记录 secret 值；排行榜 secret 缺失必须
拒绝认证同步。

`RANKING_PEPPER` 是 D1 用户键的身份材料，必须跟随数据库恢复权限备份，不得
例行原位轮换。若确需更换，先发布版本化双 key 读写／回填方案，验证旧新榜单
连续与回滚，再退役旧 key；直接替换会把全部历史拆成新的假名用户。

## 5. Dependency map

| 依赖边 | Contract probe | 变更影响 | Owner / rollback |
|---|---|---|---|
| App → User Center | `/api/version`、真实 session/progress/feedback canary | 登录、同步、反馈、80+ 站枢纽 | User Center owner；App 任务默认只读 |
| App → APIS | `Origin=https://weibian.bdfz.net`, `X-Project-Name=weibian` | AI 讲解/批改、~28 调用方 | APIS incident runbook；App 降级为离线 |
| App → content Worker | health/manifest/bundle hash | 内容热更新 | `weibian-content` version rollback |
| App → R2 | manifest/APK bytes/hash/size/signer | 安装和自更新 | immutable object + pointer；坏已装版发更高 code |
| Worker → R2 | `content-releases.js` exact key + public/Worker byte parity | 历史内容可回读 | immutable object 不删除；Worker mapping rollback |
| Worker → Assets | 当前 manifest/旧客户端兼容 bundle | 稳定指针与 v1.0 兼容 | Worker previous version |
| Worker → User Center | supplied session → canonical identity；无 Cookie 时只读匿名榜 | 榜单 `isMe` 与作答写入 | User Center binding；401 fail closed |
| Worker → ranking D1 | first server-recorded authored answer；prepared SQL aggregate | 每日／总榜 | 保留 additive event；Worker version rollback |
| Pulse → Worker analytics | meta/range/live | 运行可见性 | Pulse owner；App 不直写 |
| build → source corpora | `build_content.py --check` | 内容、stable ID、alias | 上游 owner；另开 task |
| GitHub → R2 release | asset bytes/hash 相同 | 第二分发面 | Git tag/Release + immutable R2 |

本 App 是叶子，不得修改共享 hub contract。若必须改 User Center/APIS，
按矩阵手册现扫 fan-out，并把受支持 App 全部纳入回归。

## 6. 日常值守

### 每周

```bash
curl -sS https://weibian.bdfz.net/api/health | jq
curl -sS https://weibian.bdfz.net/api/content/manifest \
  | jq '{schema,schemaVersion,contentVersion,sha256,size,counts}'
curl -sS https://img.bdfz.net/apps/weibian-android/latest.json \
  | jq '{schema,appId,version,versionCode,apkUrl,sha256,size,publishedAt}'
curl -sS https://pulse.bdfz.net/api/meta \
  | jq '.. | objects | select((.host? // "") == "weibian.bdfz.net")'
curl -sS 'https://pulse.bdfz.net/api/range?range=24h' \
  | jq '.. | objects | select((.host? // "") == "weibian.bdfz.net")'
```

同时核对：

- GitHub Release 和 R2 APK digest；
- Worker errors/requests；
- User Center aggregate（只保留 aggregate）；
- ranking D1 只读 aggregate（事件数、假名用户数、核验积分；不导出逐行身份材料）；
- feedback delivery；
- 版本 adoption/crash/ANR（若有受审核 aggregate）；
- canonical portal `i.rdfzer.com` 入口；
- 非 canonical `allinone.bdfz.net`／`portal.bdfz.net` 只作别名诊断，不作为
  本 App 发布门。

### 每月

- JDK/SDK/AGP/Kotlin/AndroidX 与 dependency/security；
- Room schema 和上一版数据库升级恢复；
- 权限、隐私说明和内容权利；
- signer backup 和公开 certificate continuity；
- R2/GitHub/manifest byte parity；
- User Center registry、nav、portal、frozen Companion disposition、Pulse。

Companion 对本项目的固定结论是 `not-applicable`；月检要确认没有后来新增的
Weibian WebView service，而不是要求把它加入 Companion。

### 每季

- 实体手机覆盖升级演练；
- 同一选定手机的可逆 expanded smallest-width／200% 字级／横竖屏／多窗口
  adaptive/accessibility 演练，并恢复读回设备基线；
- Worker rollback sandbox/受控演练；
- 内容 staged/previous restore；
- verification 是否仍足以支持 `production-supported` lifecycle。

## 7. 开发和构建

### 环境

- JDK 21: `/opt/homebrew/opt/openjdk@21`
- Android SDK: `/opt/homebrew/share/android-commandlinetools`
- Python: `/Users/ylsuen/.venv/bin/python`

### 无 mutation 的内容校验

```bash
cd /Users/ylsuen/CF/lunyu-yizhu-android
/Users/ylsuen/.venv/bin/python content/build_content.py --check
```

### 代码验证

```bash
cd /Users/ylsuen/CF/lunyu-yizhu-android
JAVA_HOME=/opt/homebrew/opt/openjdk@21 ./gradlew \
  --no-daemon \
  :app:testDirectDebugUnitTest \
  :app:testPlayDebugUnitTest \
  :app:lintDirectDebug \
  :app:lintPlayDebug \
  :app:assembleDirectDebug \
  :app:assemblePlayDebug
```

Release build 只能在 identity release card 完整、项目专用 signing 输入就绪、
prior signer/version 已核对后执行。唯一 authority 是
`/Users/ylsuen/.android/weibian-release.env`；必须按 `docs/DEPLOYMENT.md`
使用 `set -euo pipefail`、`--no-daemon`、clean build，并拒收
`app-direct-release-unsigned.apk`。code3 artifact 锁定在历史 release
checkpoint `e623e370…59e20471`，不得覆盖。current code4 artifact 来自
clean checkpoint `e65dc572…08680a9`，其 hash/size 已固定；任何后续二进制
变化必须使用同 signer、更高 versionCode 并重新走完整验收。

### 内容生成

生成会写文件，必须先取得上游和生成物 ownership：

```bash
cd /Users/ylsuen/CF/lunyu-yizhu-android
/Users/ylsuen/.venv/bin/python content/build_content.py
cp content/dist/content.json app/src/main/assets/content.json
cp content/dist/manifest.json app/src/main/assets/content-manifest.json
cp content/dist/content.json worker/public/content.json
cp content/dist/manifest.json worker/public/manifest.json
```

生成物含授权语料但仍不入 Git。上传新的不可变 R2 bundle，逐字节读回后，
更新 `content/public-content-lock.json` 和 `worker/src/content-releases.js`；
clean clone 用 `node scripts/bootstrap_public_content.mjs` 恢复精确内容。

## 8. 发布

### 8.1 发布前 release card

必须记录：

- clean commit/tag；
- base/direct/play package；
- versionName/versionCode 与 prior accepted code；
- signer certificate current/prior；
- APK/AAB hash/size；
- Room schema/migration；
- content version/schema/digest/rights；
- Worker current/previous version；
- User Center/Pulse/feedback/phone/tablet/upgrade evidence；
- R2 immutable URL；
- rollback 和未过门。

current release card 是 `e65dc572af19ed99cf520d52aa01de72508680a9`、
CI run `30516534134` 与本手册记录的三个 exact artifact。
`e623e370…59e20471` / run `30466463323` 仅是 v1.1.1 historical checkpoint。
任何后续二进制修复仍必须使用同 signer 和更高 versionCode。

### 8.2 Worker/内容

先上传不可变 R2 bundle/delta 并逐字节读回，再追加 release mapping、更新
manifest、dry-run、记录 current version，最后部署 Worker 指针：

```bash
cd /Users/ylsuen/CF/lunyu-yizhu-android/worker
npx wrangler deploy --dry-run
```

正式 deploy 只在 task 明确授权、内容 rights/hash、cache contract、App
差异版本导入和回滚均通过后执行。不得覆盖 R2 内容寻址对象，也不得把
`/api/content/bundle` 兼容 URL 标成 immutable。

只供实体差异内容验收的 canary Worker version
`8207191d-81aa-4367-b403-7c6bdd32d27e` 已完成测试且当前不承载流量；
双机内容验收结束时 ordinary production 已恢复为
`64f3c319-e3b8-429e-a49c-1e333fd2e15d`；其后 verified-answer ranking v2
与读路径加固已由
`e16da332-cbb5-46fd-82c8-ae7a6d4c69c0` 承载并验证；当前 landing release
由 `1ce95b1a…@100%` 承载，`e16da332…` 是立即 rollback。B bundle
`4a97b261…e3703`（871,334 bytes）与 A→B delta `83d407be…8b1f`
（259 bytes）已 immutable 上传并公开读回；LE2120 与 IN2020 两台实体手机
均通过真实 delta、故意错误 digest 后 full fallback、装置 SHA、重启持久化
与 final code3 恢复；selected IN2020 后续又通过 exact code4 的
corrupt-active → previous slot 物理恢复。

### 8.3 APK

顺序固定：

1. signed content-addressed APK；
2. immutable release metadata；
3. 可选便利别名；
4. 公开 bytes/hash/size/signer readback；
5. `latest.json` 最后；
6. GitHub Release 与公开入口；
7. 安装后重验。

v1.0.0 是第一个已接受 release，没有更低 production APK 可作为已安装客户端
回滚。坏版已安装后只能用同 signer、更高 versionCode 修复。

Landing page 必须链接到 current Direct release 的内容寻址 APK，不能链接
`latest.apk` 便利别名。R2 pointer 与 production landing 均是 v1.1.2/code4；
deployment `3f5d9c74…` 由 `1ce95b1a…@100%` 承载，`e16da332…` 是 exact
rollback。普通流量已通过 exact API、invalid-session 401、Pulse、immutable
APK 与桌面／390 px 真实浏览器验证。

## 9. 监控和验收

### Backend

通过条件：

- health `ok=true`；
- manifest schema/version/counts 正确；
- bundle bytes/hash/size 与 manifest 一致；
- Pulse meta/range/live 收录 Worker，无异常错误；
- User Center 和 APIS 安全 probe 正常。

### App

不能仅用 emulator。production-supported 至少需要：

- 从舰队登记的 OnePlus 9 Pro `LE2120`（`c5467d2b`）或 OnePlus 8 Pro
  `IN2020`（`6393cccf`）选定并记录一台实体手机；该机安装 exact 签名候选
  并通过 package 唯一性、覆盖升级、cold/foreground/Back、核心流程、
  离线/恢复、本机资料/Session/outbox/content version 持久化、反馈、自更新
  与 scoped fatal/ANR；该机不可达或任一门失败即 fail closed，第二台手机与
  模拟器不得替代；
- 同一手机保存 size/density/font/rotation/proxy/keep-awake 后，使用可逆
  expanded smallest-width、200% 字级、横竖屏与多窗口通过 adaptive gate，
  再恢复并读回原始基线；
- data-safe clean install：使用同机 disposable Android user/profile 或
  另经批准的可验 backup/restore，不卸载或清除 owner profile；
- v1.0.0 → 更高 code 覆盖升级；
- cold/force-stop/foreground/back/rotation/multi-window/offline/recovery；
- canonical 真实账号登录、同步、登出、重启读回；当前 User Center
  `/api/logout` 无 token denylist，不得冒称 server-side revoke；
- feedback canary → API → aggregate D1 → Telegram receipt；
- AI 讲解和高考批改；
- 差异内容版本下载、hash、导入、重启、rollback；
- scoped logcat 无 fatal/ANR；
- direct/Play 渠道行为分离。

截至当前，IN2020 已经由真实 App updater 从 historical code3 原位升级到
exact code4 `956810c9…e15c3`，资料／Session、榜单、反馈、offline/recovery、
rotation/multi-window、AI／注释、current-update、single-package 与补充
expanded-layout 均通过并恢复基线。随后以 disposable Android user/profile
映射同一 exact code4 安装路径，验证 0/512 clean state、游客分区、章句、
译文／注释、手动自检“已是最新版本”与 scoped log；切回 owner 后删除临时
user。canonical 账号闭环使用本机 env 凭据：新增一条非计分进度并同步，
Pulse aggregate progress rows 7→8、users 仍为 1；冷启读回、登出、未登录
冷启、重新登录读回均通过。临时测试 package 与 credential-bearing 临时文件
已移除。切回 owner 后再次 cold launch 为 204 ms，App 显示 canonical 账号
已连接、已读 3 章且无待同步；设备只剩 user 0，Weibian 只有
`net.bdfz.weibian.direct`。size 1080×2376、density 450、font 1.0、
auto-rotate 1、user rotation 0、global/Wi-Fi proxy None、stay-awake 15 与
timeout 2147483647 均读回，近 15 分钟无 scoped fatal/ANR。User Center 无
token denylist，故不冒称 server-side revoke。
LE2120 已安装同一 code4，登录、榜单与反馈通过，随后由 owner 叫停；其
temporary Wi-Fi proxy 是否已人工恢复为 None 尚未确认，未经重新授权不得再
触碰；它不再是本 release 的必要门。
physical active-corrupt → previous 已在 disposable user 10 中用同 signer
临时 instrumentation 关闭：871,333-byte active 与 previous 起始 SHA 都为
`fc68413c…ffa75`；只把 active offset 0 从 123 改为 122 后坏 SHA 为
`f89eb7b1…35554`。exact code4 冷启 353 ms 后 active 恢复原 SHA，
previous/staged/failed 均不存在，512 章 UI 与 scoped fatal/ANR 通过。
user 10、helper package、设备暂存和全部本机签名测试产物已删除；owner
user 0 的 App 从未卸载或清资料，测试后 exact APK、唯一 package 与设备基线
均与测试前一致。
User Center v242 已 live；v240 是 exact feedback rollback。

## 10. 故障排查

### 登录

| 现象 | 原因与处理 |
|---|---|
| “登录成功，但服务器没有返回会话” | User Center 未下发 `bdfz_uc_session`；查 `/api/version` 和 incident runbook |
| “注册入口已关闭” | 当前预期：服务端 `registration-disabled`；不要在 App 新建用户表 |
| 新同学用希悦密码登录不成功 | 预期：2026-12-01 起第一次希悦密码登录不再建立账号；请改用「用论坛账号登录」 |
| 点「用论坛账号登录」后浏览器完成了却没回到 App | App Link 未验证时系统不会把回跳交给 App（Android 12 及以上直接留在浏览器）：核对 `https://my.bdfz.net/.well-known/assetlinks.json` 的包名与签名证书，以及设备上 `pm get-app-links net.bdfz.weibian.direct`（Android 12 及以上）；debug 包签名不同，不会通过验证 |
| “这次登录已超时／已失效，请再试一次” | 预期：本机尝试十分钟过期；一次性代码 90 秒、只能用一次，App 不重试。再点一次即可 |
| “找不到可用的浏览器” | 设备没有能打开网页的应用；安装或启用浏览器后重试 |
| 反复登录失败 | 停止重试，避免锁定；核对账号规范化和 User Center 状态 |
| 重装后需重登 | 预期：Keystore session 不跨设备恢复 |
| 登录后进度未回 | 手动同步；核对 GET `?site=weibian` 与 PUT `body.siteKey=weibian` |
| 换账号看到前一账号状态 | P0；停止同步并检查本机账号隔离，不得清库掩盖 |

### 同步

| 现象 | 处理 |
|---|---|
| “待同步 N 条”不下降 | 保留队列；查网络/session/API，不手工删队 |
| 两设备不一致 | 双方各手动同步；核对 monotonic merge，不接受回退 |
| 游客登录后担心覆盖 | 当前策略合并较优记录；需继续验证账号归属隔离 |
| 重复写入 | 检查 itemKey PUT；补齐 `clientMutationId` 前不得宣称完整事件幂等 |

### APK 更新

| 现象 | 处理 |
|---|---|
| “更新检查暂不可用” | 非阻断；查 manifest HTTP/schema/size |
| 检查不到新版 | 手动强制；核对 versionCode 严格增加 |
| “更新地址不在允许范围内” | URL 必须在 `apps/weibian-android/` |
| “清单与当前应用不匹配” | Direct 必须精确为 `net.bdfz.weibian.direct`；先查实际 APK package 和 manifest |
| Play 看不到 direct 入口 | 预期；Play 不得 sideload |
| hash/size 不符 | P1；停止 pointer/入口，保全 artifact，不覆盖 immutable object |
| signer 不符 | P0；停止发布，不引导卸载接受陌生 signer |

### 内容更新

| 现象 | 处理 |
|---|---|
| manifest 变了但内容不生效 | 检查 stable bundle 的 immutable CDN 缓存和 hash mismatch |
| 下载后回落内置包 | 核对 bundle hash、schema、解析错误和 active meta |
| 某章注释不可点 | 查 `unresolvedMarkers`；雍也 6.7、6.26 是已知上游缺口 |
| 注释序号错 | 改上游另开 task，重跑管线；不要手改生成物 |
| 真题未回挂 | 检查 LCS 阈值和 source；无材料微写作可不挂 |
| 需要回滚 | 启动会清除不完整 staged；可回退 previous；不得删除学习记录 |

### Portal/登记

| 现象 | 处理 |
|---|---|
| `i.rdfzer.com` 没有 Weibian | 这是 canonical portal 故障；检查当前 Pages deployment、源条目与 rollback |
| `allinone.bdfz.net`／`portal.bdfz.net` 522 | 非 canonical 别名的既存状态；不得把它误报为本 App portal gate |
| User Center 看不到 Weibian | v242 registry/feedback 已 live；检查 `/api/sites` 与 current deployment，必要时把 Worker 精确回滚到 v240 `96b9db71…ffd2f`；不得从未审工作树 deploy |
| Companion 出现 Weibian WebView entry | 违反已接受的 `not-applicable` disposition；移除该 entry，不新增 WebView service |
| Pulse 没数据 | 先看 meta 是否登记，再看 range source/coverage；request 不等于用户 |

## 11. 回滚

### Worker/内容

当前 immediate rollback version:

```text
e16da332-cbb5-46fd-82c8-ae7a6d4c69c0
```

操作前重新读取 `wrangler versions list/deployments list`，确认它仍是目标
previous version。不要凭文档直接回滚。

```bash
wrangler rollback <REVIEWED_PREVIOUS_VERSION_ID> \
  --name weibian-content \
  --yes
```

回滚后复验 health、manifest、bundle hash、App import 和 Pulse。

物理内容验收 canary `8207191d-81aa-4367-b403-7c6bdd32d27e` 当前不承载
流量；`64f3c319-e3b8-429e-a49c-1e333fd2e15d` 只是该历史双机内容 canary
结束时的 restore anchor，**不是当前 rollback**。当前 rollback 以本节开头的
live readback 为准。若未来临时提升 canary，结束后仍须重复 production
version 恢复与 health／manifest 读回。

### APK

- `latest.json` 指错：先保存当前 pointer bytes/hash，再回指已验证 artifact。
- current code4 已安装坏版只能发同 signer、更高 code 修复；恢复 historical
  v1.0.0 pointer 只能停止推广，不能把已安装 App 降级。
- immutable APK 不覆盖、不删除。
- GitHub Release 是审计面，不以删除 Release 代替客户端修复。

### Room/User Center

- migration 只向前；
- 不清 Room/D1/User Center 作为回滚；
- backend 新字段优先 dormant；
- 先证明修复版可读现有 schema，再发更高 code。

## 12. 已知故障模式与经验

1. User Center progress 读用 `site` query，写用 `siteKey` body；两边不能凭名称
   猜成相同。
2. 朱砂色接近 error，不能表示“答对”；正确状态用青瓷。
3. `fillMaxSize().widthIn()` 不能实现大屏限宽；要由父容器约束。
4. AI 网关可能返回 Markdown；纯文本 UI 需要稳定 prompt/renderer contract。
5. 内容包通过 R8 不能只看 APK 大小；必须读取包内 asset 并比 bytes/hash。
6. mutable bundle URL 配 `immutable` 会造成 manifest 新、bundle 旧。
7. public Git 不含语料不等于 APK/Worker 没有再分发内容；权利审查要看全部分发面。
8. GitHub Release、R2、Worker、Pulse 各自成功仍不等于实体设备验收。
9. Profile 的单一 `LazyColumn` 里，收藏与笔记不能只用相同 `chapterId` 当 key；
   同章同时出现会触发 duplicate-key crash。现在使用 section-namespaced key，
   并由单测和实体 OnePlus pre-final code 3 候选整页滚动回归锁定。
10. `latest.json` HTTP 200 不是 self-update 验收；`appId` 必须精确匹配
    `net.bdfz.weibian.direct`，且要由实体 Direct App 完成读取和升级验证。

## 13. 技术债和阻塞项

| 优先级 | 项目 | 关闭证据 |
|---|---|---|
| 历史设备风险（非 release blocker） | LE2120 final code4 矩阵与 Proxy=None 未确认 | owner 已叫停且新单机政策不要求触碰该机；保留既有登录/榜单/反馈证据，只有未来另选 LE2120 为门机时才须重新授权并先恢复基线 |
| Shared-hub debt（非 App lifecycle 硬门） | User Center clean source 未对账 | 将已 live 的单一 registry object 归并到经审 clean Git source；在此之前禁止普通 hub deploy，并验证 production bundle parity |
| P2 | 注册 UI 预留但服务关闭 | User Center 正式开放或明确永久不支持；2026-12-01 起新同学改走论坛账号登录（源码已实现，待发布与实体验收） |
| P2 | 论坛账号登录未做实体手机验收 | 随其发布的版本在选定门机完成 §3.3 补记所列各项 |

## 14. 后续变更

任何新功能、共享 hub 改动、新 release、内容分发扩展或 production 状态提升
都必须另开 task。优先顺序：

1. 另开共享枢纽维护 task 对账 User Center clean source；保持 v242 current
   与 v240 exact rollback；这项技术债不用于阻断已验证的 Weibian App
   lifecycle；
2. Play store。

## 15. Closeout

任务结束必须记录：

- changed files/production resources；
- tests、设备 serial、live endpoints；
- commit/tag、Worker version、APK/hash/signer；
- rollback；
- dirty tree；
- unresolved。

更新 `reports/agent_action_log.jsonl` 的 `change`、`verify`、`closeout`。
canonical report 被另一个 active owner 持有时不得抢写；在 handoff 明确指出
待其收口后补 association index。
