# MindScore

MindScore 是一套可自行部署的開源績效管理系統，供團隊記錄 **KPI** 量測資料、更新 **OKR** 進度，並用 **平衡計分卡（BSC）** 彙整策略目標的分數。團隊也可以記錄改善計畫，追蹤各項工作的負責人、期限和進度。

[快速開始](#快速開始) · [試看展示資料](#試看展示資料) · [管理儀表板](#管理儀表板) · [程式模組](#程式模組) · [Apache 2.0](LICENSE)

![MindScore 的 AE01 KPI 報表，顯示全年趨勢、每月目標與實績，以及完整選單](backend/doc/mindscore-ae01-full.png)

## 團隊如何使用 MindScore

- **檢討績效**　比較每期的目標與實績，查看 KPI 分數、OKR 進度和策略目標的加權結果。
- **確認風險**　使用者可在 AJ02 從既有評分快照產生績效訊號，再到 AJ04 查看依規則產生的洞察。團隊可根據佐證資料判斷哪些問題需要處理。
- **追蹤工作**　在 AH02 建立行動項目，指定負責人、期限與來源，再從 AH05 查看各項工作的 PDCA 階段和進度。

## 營運回顧範例

**新客戶持續增加，為什麼顧客體驗只有 59.2 分？** 以下以一家虛構的訂閱服務公司為例，說明如何查閱月報、拆解計分卡分數，以及查看客服團隊的工作進度。

> 七張截圖均擷取自 MindScore 實際操作畫面，使用虛構展示資料，可點圖放大。展示庫包含 4 個部門、8 項 KPI 的 96 筆月量測、8 個 OKR 目標、16 項關鍵成果、48 筆進度更新及 16 項行動。可選擇匯入 [2026 年展示資料](backend/doc/demo-data.sql)，詳見[快速開始](#快速開始)。

## 管理儀表板

![管理儀表板的四項摘要與 KPI、OKR、行動警示清單](backend/doc/mindscore-dash.png)

12 月的 KPI 平均為 **80.13 分**，第四季 OKR 平均進度為 **74.13%**。管理者可以先看儀表板中的 9 筆警示，再切換到組織、計分卡、逾期行動或風險目標視圖。這次值得一起追蹤的是「首次回覆達標率」與「縮短客戶等待時間」。

## KPI 月報

**新增付費企業創年度新高，達成率卻下降了。** 11 月新增 175 家，達到目標 180 家的 97.22%。12 月新增 188 家，目標也提高到 200 家，達成率降為 94%。對照上方分數趨勢和下方目標、實績長條圖，就能看出差異。

![新增付費企業的 12 筆月分數、趨勢與目標實績比較](backend/doc/mindscore-kpi.png)

每項 KPI 可指定負責組織或成員，設定公式、彙總方式與評分規則。輸入量測資料後，可從分數快照回查計算來源。範例中儀表顯示的是 1 月的 54 分，全年月平均為 78.51 分。

## OKR 季報

第四季「擴大企業客戶規模」的兩項關鍵成果分別達到 96% 和 88%，等權計算後進度為 **92%**。相較之下，「縮短客戶等待時間」只有 **36%**。選取左側目標，即可在右側檢視推動計畫、關鍵成果、歷次 Check-in 與信心分數。

![第四季八個目標的進度與狀態，右側展開企業客戶成長目標的兩項關鍵成果](backend/doc/mindscore-okr.png)

## BSC 平衡計分卡

這份計分卡把 8 個策略目標分成四個等權構面。每個目標各連結一項 KPI 與一個 OKR，並保留評分快照。下圖節錄財務成長與顧客體驗兩個構面。

![策略快照節錄，對照財務成長 89.80 分與顧客體驗 59.20 分的目標明細](backend/doc/mindscore-bsc.png)

**顧客體驗的 59.2 分怎麼來？** 「強化長期客戶關係」得 71 分。「縮短客戶等待時間」則由首次回覆達標率的 KPI 分數和客服 OKR 進度加權計算，得到 **55 × 60% + 36 × 40% = 47.4 分**。兩個目標各占一半，平均就是 59.2 分。

四個構面各占 25%，總分為 (89.80 + 59.20 + 87.90 + 74.00) ÷ 4 = 77.725，四捨五入後為 **77.73 分**。

## 風險洞察與建議

展示資料包含 6 筆由規則產生的洞察，其中「首次回覆達標率」被列為高風險。管理者可以在 AJ05 查看佐證資料，判斷是否需要調整客服安排。

![規則產生的六筆 KPI 與 OKR 洞察，包含來源、嚴重程度及處理狀態](backend/doc/mindscore-insight.png)

若決定採用某項建議，使用者可在 AJ05 選擇行動計畫，再按「Create action item」建立行動項目。系統會保留與來源洞察的關聯。若需要 AI 協助撰寫建議，可另行設定 OpenAI 或 Gemini。KPI 與策略評分使用設定的公式和權重，無需 AI 金鑰。

## PDCA 行動追蹤

截圖拍攝時，4 個改善計畫共有 **16 項行動，7 項完成、3 項逾期**。其中「增設尖峰時段客服人力」進度只有 45%，已超過期限。這項行動直接連結「首次回覆達標率」KPI。展示資料中的 16 項行動都已預先建立，來源為 KPI 或 OKR，並未經過 AJ05 的建議轉換步驟。

**45% 代表工作進度。** 要判斷客服表現是否改善，團隊還需比較後續月份的首次回覆達標率，並評估人力調整與其他因素的影響。

![行動報表顯示 PDCA 各階段數量、進度、到期日、逾期標記、負責人與來源](backend/doc/mindscore-action.png)

## 快速開始

本機試用需準備 JDK 21、Maven、Node.js 與 npm，以及 MariaDB 伺服器和命令列工具。以下步驟從專案根目錄開始，展示 SQL 已使用 MariaDB 12.3 測試。

### 1. 建立獨立的展示資料庫

> **僅在全新的空白資料庫執行。** [mdscore.sql](backend/doc/mdscore.sql) 會刪除並重建同名資料表。請勿在正式環境或已有資料的庫執行。若只要基本安裝，略過最後一行。

在專案根目錄執行 `mariadb --default-character-set=utf8mb4 -u root -p`，登入後逐行執行。若建立資料庫失敗，請先停止並確認庫名。

```sql
CREATE DATABASE mindscore_demo CHARACTER SET utf8mb4;
USE mindscore_demo;
SOURCE backend/doc/mdscore.sql
SOURCE backend/doc/demo-data.sql
```

展示檔會將兩個預設組織改名、加入兩個部門、調整評分色階，並載入案例與快照。請只匯入一次。展示檔不會建立登入帳號或變更登入密碼。

### 2. 啟動後端

在本機設定 [db1-config.properties](backend/app/src/main/resources/db1-config.properties)，將 `db1.datasource.jdbcUrl` 的資料庫名稱從 `mdscore` 改為 `mindscore_demo`，保留原有連線參數。設定有此庫存取權的 `db1.datasource.username` 與 `db1.datasource.password`。請勿提交本機密碼，詳見[資料庫密碼設定](README-database.md)。

```sh
cd backend
mvn -DskipTests package
cd app
java -jar target/mindscore-app-0.0.5-SNAPSHOT.jar --server.address=127.0.0.1
```

### 3. 啟動前端

另開終端機，從專案根目錄執行以下指令。前端預設連線至 `http://localhost:8088/api`。

```sh
cd frontend-v-nx
npm install
npm run dev
```

開啟 [http://localhost:8077](http://localhost:8077)，使用初始化資料庫的管理員帳號 `admin` 和對應密碼登入。

## 試看展示資料

展示資料的日期固定在 **2026 年**。若畫面預設顯示其他年度，請手動切換。逾期數會隨查詢日期變化。

| 想看什麼 | 操作 | 預期結果 |
|---|---|---|
| 首圖的 KPI 報表 | AE01 → NEW 新增付費企業 → 月 → Range → 2026-01 至 2026-12 → Query，每頁選 30 筆 | 12 筆，平均 78.51 分，6 筆達標、5 筆需關注、1 筆落後 |
| 季度目標 | AF06 → 2026 年第四季 → 縮短客戶等待時間 | 進度 36% |
| 策略分數 | 在 Strategy / BSC 快照報表選 2026-12，檢視顧客體驗 | 顧客體驗 59.20 分，整體 77.73 分 |

## 程式模組

| 模組 | 選單名稱 | 說明 |
|---|---|---|
| `MD_PROG001D` | `AA. 基本資料` | 組織單位與組織成員 |
| `MD_PROG002D` | `AB. 計算規則` | 公式、彙總方式、公式推薦規則 |
| `MD_PROG003D` | `AC. KPI` | KPI 主檔與 Owner 綁定 |
| `MD_PROG004D` | `AD. KPI Measure data` | KPI 資料輸入與分數快照 |
| `MD_PROG005D` | `AE. KPI Report` | KPI 報表與 Dashboard |
| `MD_PROG006D` | `AF. OKR` | OKR Cycle、Objective、Key Result、Check-in、Snapshot、Report |
| `MD_PROG007D` | `AG. Strategy / BSC` | 策略工作區、主題、目標、連結與策略快照報表 |
| `MD_PROG008D` | `AH. Action / PDCA` | Action Plan、Action Item 與 Action / PDCA Report |
| `MD_PROG009D` | `AI. Dashboard` | 跨 KPI / OKR / Strategy / Action 的管理儀表板 |
| `MD_PROG010D` | Insight / LLM | Signal, Rule, Insight, Evidence, Recommendation, LLM and Action follow-up |

## 開發與部署文件

- [Spring Boot 後端](README-backend.md) · [Nuxt 前端](README-frontend.md) · [資料庫密碼設定](README-database.md)
- [K3s 部署](README-k3s.md) · [K3s 與 kube-vip](README-k3s-kube-vip.md) · [MQTT](README-mqtt.md)

## 專案來源

MindScore 基於 Qifu 應用架構開發，並延伸自：

- https://github.com/billchen198318/hillfog
- https://github.com/billchen198318/qifu4

## 授權

MindScore 採用 [Apache License 2.0](LICENSE)。
