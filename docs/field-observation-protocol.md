# LakeWatch UM — 实地观察记录表（替代问卷的证据采集）

> 目标：全组出动 1–2 次，采集 30+ 条真实观测记录（照片+定位+指标），作为 App 种子数据、报告 User Study 与视频 Stakeholder Validation 的证据。
> 分工建议：7 人分 2–3 队，每队负责 2–3 个点位；每点位至少去 2 次（不同日期，理想是一次晴天、一次雨后）。

## 点位选择（6–8 个，到了现场按实际可达性定）

- Tasik Varsiti 3 个点：North Bank、South Outlet、West Bank（步道边拍摄）
- Sungai Anak Air Batu — Bridge 1 个点；Rimba Ilmu Stream 1 个点（植物园内自然溪流，现场校准坐标）
- Sungai Pantai 2 个点：Campus Reach、Jalan Pantai Baharu Bridge（只在岸上步道/桥上拍摄，不下水、不翻栏杆）
- Sungai Klang — Abdullah Hukum 1 个校外下游点（Sungai Pantai 最终汇入处附近，桥上拍摄）

点位坐标（2026-12-25 按 OpenStreetMap 水体几何吸附校准，seed v4）：

| 点位 | 纬度 | 经度 | OSM 依据 |
|---|---|---|---|
| Tasik Varsiti — North Bank | 3.11934 | 101.65780 | 湖面 way 278003936 内近北岸 |
| Tasik Varsiti — South Outlet | 3.11886 | 101.65856 | 湖面 way 278003936 内近东南岸 |
| Tasik Varsiti — West Bank | 3.11938 | 101.65695 | 湖面 way 278003936 内近西岸 |
| Sungai Anak Air Batu — Bridge | 3.12017 | 101.65526 | 河道 way 138206887 线上 |
| Rimba Ilmu Stream — Botanic Garden | 3.12953 | 101.65842 | 植物园南缘无名溪流 way 1031930243 线上，现场再校准 |
| Sungai Pantai — Campus Reach | 3.11820 | 101.66353 | 河道 way 1572261902 线上 |
| Sungai Pantai — Jalan Pantai Baharu Bridge | 3.11761 | 101.66386 | 河道 way 1572261901 线上 |
| Sungai Klang — Abdullah Hukum (off-campus) | 3.11764 | 101.67453 | 河道 way 139216938 线上 |

每个点位第一次到访时记录：点位名（自拟，如 Lake-A North Bank）、GPS 坐标（手机地图长按复制）、一张全景照、周边环境一句话（步道/食堂后方/停车场边等）。

## 每条观测记录什么（与 App 字段一一对应）

| 字段 | 怎么记 |
|---|---|
| 日期时间 | 自动 |
| 点位 | 上面定的点位名 |
| 照片 | 2 张：一张水面近景（看垃圾/藻类/水色）、一张岸线全景 |
| 水色 | clear / greenish / brown / grey 四选一 |
| 漂浮垃圾 | none / few items / many items |
| 藻类覆盖 | none / patches / extensive |
| 气味 | none / mild / strong |
| 野生动物 | 看到什么记什么（鱼、鸟、蜥蜴等），没看到留空 |
| 备注 | 异常情况一句话（如「雨后水位明显上涨」「岸边有倾倒的建筑垃圾」） |

记录方式：App 没做出来之前，先用手机备忘录/共享表格按上表记，照片原图保留（带 EXIF 定位更好）。数据发我，我整理成种子数据集和报告图表。

## 观察时顺带做的三件事（都是真实证据）

1. **问题证据照**：拍下最典型的垃圾堆积、藻类爆发、水色异常照片，报告 Introduction 和视频开场直接用。
2. **点位对比笔记**：哪个点位最差、可能原因是什么（靠近食堂？排水口汇入？），写进报告的问题分析。
3. **流程计时**：每人完整走一遍「拍照→填指标」流程并计时，验证 NFR1 的 60 秒目标，数据写进测试章节。

## 安全与合规

- 只在步道和岸边活动，不下水、不攀爬栏杆，雨天路滑注意安全。
- 照片以水面和岸线为主，避免拍到可识别的人脸。
- 不采集水样、不接触污水；这是视觉观察，不是水质检测，报告里如实说明。
