# MindScore

MindScore 是一套協助團隊設定目標、衡量績效並追蹤改善進度的管理系統。團隊可以用 **KPI** 比較每月目標與實績，用 **OKR** 追蹤季度目標，透過**平衡計分卡（BSC）**檢視策略成效，並用 **PDCA** 追蹤改善行動。

![MindScore 的 AE01 KPI 報表，顯示全年趨勢、每月目標與實績，以及完整選單](backend/doc/mindscore-ae01-full.png)

[管理儀表板](#管理儀表板) · [KPI](#kpi-月報) · [OKR](#okr-季報) · [BSC](#bsc-平衡計分卡) · [洞察](#風險洞察與建議) · [PDCA](#pdca-行動追蹤) · [後端設定](README-backend.md) · [前端設定](README-frontend.md)

**新客戶持續增加，為什麼顧客體驗只有 59.2 分？** 以下用一家訂閱服務公司的年度營運回顧，示範如何從管理儀表板找到客服瓶頸，並追蹤改善進度。

> 七張截圖均擷取自 MindScore 實際操作畫面，使用虛構展示資料，可點圖放大。展示庫包含 4 個部門、8 項 KPI 的 96 筆月量測、8 個 OKR 目標、16 項關鍵成果、48 筆進度更新及 16 項行動。這些資料未納入預設安裝。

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

系統依解讀規則產生洞察。這次共有 6 筆，其中「首次回覆達標率」被列為高風險。管理者可檢視佐證資料與改善建議，再從洞察或建議建立行動。

![規則產生的六筆 KPI 與 OKR 洞察，包含來源、嚴重程度及處理狀態](backend/doc/mindscore-insight.png)

這裡的洞察由規則產生。若需要文字分析與建議，可另行設定 OpenAI 或 Gemini，並透過 LLM Run Log 查閱執行紀錄。KPI 與策略評分由系統依設定的公式和權重計算。

## PDCA 行動追蹤

4 個改善計畫共有 **16 項行動，7 項完成、3 項逾期**。其中「增設尖峰時段客服人力」進度只有 45%，已超過期限。從同一列就能查到負責人、執行階段和來源指標，方便下次會議追蹤客服改善成效。

![行動報表顯示 PDCA 各階段數量、進度、到期日、逾期標記、負責人與來源](backend/doc/mindscore-action.png)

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

## 專案結構

```text
backend/app
  後端應用程式

frontend-v-nx
  前端應用程式

backend/doc
  DDL、功能規劃與程式安排文件
```

## 資料庫密碼加密

資料庫連線設定位於
`backend/app/src/main/resources/db1-config.properties`。`db1.datasource.password`
可使用明文，也可使用 Jasypt 的 `ENC(...)` 加密格式。

### 使用 DatabasePasswordJasyptTest

可使用
`backend/app/src/test/java/org/qifu/test/DatabasePasswordJasyptTest.java`
產生加密後的資料庫密碼：

1. 在 `testEncryptAndDecryptDatabasePassword()` 中，將 `rawPassword` 改成實際的資料庫密碼。
2. 將 `encryptorPassword` 改成應用程式使用的 Jasypt 密鑰。本機使用預設設定時，密鑰為 `mindscore-dev-jasypt-key`。
3. 以 JUnit 執行 `testEncryptAndDecryptDatabasePassword()`。
4. 從 Console 找到 `cipherText>>>` 後面的密文，包成 `ENC(...)` 後寫入 `db1-config.properties`：

```properties
db1.datasource.password=ENC(cipherText 輸出的密文)
```

### 使用 Jasypt 1.9.3 CLI

也可以將 `jasypt-1.9.3.jar` 放在目前目錄，然後於 PowerShell 執行：

```powershell
java -cp "jasypt-1.9.3.jar" `
  org.jasypt.intf.cli.JasyptPBEStringEncryptionCLI `
  input="mariadb-password" `
  password="mindscore-dev-jasypt-key" `
  algorithm="PBEWithMD5AndDES" `
  ivGeneratorClassName="org.jasypt.iv.NoIvGenerator" `
  verbose=false
```

CLI 只會輸出密文本身，寫入 `db1-config.properties` 前需自行加上 `ENC(...)`：

```properties
db1.datasource.password=ENC(CLI 輸出的密文)
```

加密使用的密鑰必須與 `JASYPT_ENCRYPTOR_PASSWORD` 完全一致。若未設定此環境變數，
`application.properties` 的本機預設密鑰為 `mindscore-dev-jasypt-key`。生產環境應設定自己的
`JASYPT_ENCRYPTOR_PASSWORD`，並以相同密鑰重新產生密文；否則應用程式啟動時將無法解密及綁定
`db1.datasource.password`。

## 目前狀態

目前主要功能已推進到 Phase 14 Insight / LLM：

- 基本資料
- 計算規則
- KPI 主檔、資料輸入、分數快照與報表
- OKR Cycle、Objective、Key Result、Check-in、Snapshot 與 Report
- Strategy / BSC 維護與策略快照報表
- Action / PDCA 維護與報表
- 跨領域管理儀表板
- Insight / LLM
- Insight Evidence / Recommendation
- LLM Recommendation generation
- Recommendation to Action follow-up

Phase 14 已完成。

## 專案來源

MindScore 基於 Qifu 應用架構開發，並延伸自：

- https://github.com/billchen198318/hillfog
- https://github.com/billchen198318/qifu4
