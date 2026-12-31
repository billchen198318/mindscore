# MindScore 功能測試紀錄

截至第六輪，48 項均已執行並通過。第六輪依確認後的規則複測 REP-03、OKR-04、DSH-01。各輪為累計驗證，並未在最後版本一次重跑全部案例。

## 首輪測試

2026-12-31，對照 [48 項案例](bug_audit_01.md)。通過 25 項，未測 7 項，部分 11 項，待確認 3 項，失敗 2 項。部分代表僅完成部分步驟，待確認代表已觀察到差異，需釐清產品規則。

使用 Windows、Java 21、MariaDB 12.3 獨立實例與專案 mdscore.sql，後端 8088、前端 8077。Nuxt 開發模式出現 Vite Node IPC 500，改用 npm run build 產出的正式版。Playwright 以無頭 Edge 登入並開啟 31 個功能首頁，逐頁確認網址、選單及初始回應，未觀察到 HTTP 錯誤。未自動查詢的功能另用 API 驗證。PeriodKeyUtilsTest 3 項全數通過。

除標明 Edge 的操作外，案例以 Playwright APIRequestContext、測試資料及 SQL 查核。組織 A/B 使用 A001/B001，K1、K2、K3 使用 AUD01 前綴，分別為 ALL、MONTH、停用。基準目標 100，採內建 BIGGER_IS_BETTER_LINEAR。測試庫與現有服務分離。

## 可重現問題

### F01　新安裝缺少 Signal 表，阻斷 AJ02 與後續評估

1. 空庫只匯入 [mdscore.sql](mdscore.sql)，登入後送出 MD_PROG010D0002/findPage，使用空 field 與第一頁。
2. 查詢、generateKpiBySnapshot、generateStrategy 回傳 HTTP 500。MariaDB 1146 指出 mdscore.md_performance_signal 不存在。[Mapper](../app/src/main/resources/org/qifu/md/mapper/MdPerformanceSignalMapper.xml) 直接查詢此表。
3. 只在測試庫套用 [業務 DDL 第 9.1 節](mindscore_business_ddl_20260610.md) 的建表語句後，KPI、OKR、策略、行動與指定快照均成功產生 Signal。建議同步安裝檔與升級腳本，再以空庫重測。其餘結果不代表原安裝檔已修正。

### F02　OKR 報表取到最早日期的快照

目標 O3 的 2026-03-15 快照為 0，03-23 為 70。呼叫 MD_PROG006D0006/hierarchy，指定 cycleOid=C1，分別省略 periodKey 及傳入 2026-03-23。兩次 objective.progressValue 均為 70，snapshot 卻回 03-15 的 0。預期取截至查詢日的最新值 70。

[loadLatestSnapshot](../app/src/main/java/org/qifu/md/api/MdPROG006D0006Controller.java) 取第一筆，實際 SQL 為 `ORDER BY PERIOD_KEY, SNAPSHOT_AT DESC`，只有第二欄降冪。建議兩欄都明確降冪，並驗證截止日期早於最新快照的情況。

### F03　刪除量測仍影響報表平均，待確認有效分數政策

K1 在 A 的 1 月為 60、2 月為 90。先查兩個月產生快照，再刪 2 月量測。重查 2 月仍為 90。資料庫只剩 1 月月量測，2 月快照仍在。trend 與 targetActual 仍回兩筆，summary 回 kpiCount=2、avgScore=75。若報表反映現行量測，應只剩一筆、平均 60。需分開確認歷史留存與現行查詢規則。

### F04　管理儀表板與行動報表的組織範圍不同，待確認

在測試資料共 7 筆行動時，Dashboard 選組織 A，Action 顯示 7 筆，行動報表選 A 為 Org Owner 得 0 筆。[儀表板服務](../app/src/main/java/org/qifu/md/logic/impl/ManagementDashboardLogicServiceImpl.java) 呼叫行動報表時建立空條件。若此區固定顯示全體行動，建議標示範圍。

### F05　規則 API 未帶 actionExpr 時回傳 500

MD_PROG010D0003/save 傳入 ruleCode、ruleName、ruleType、sourceType、conditionExpr、severity、enabledFlag，未帶 actionExpr。資料庫回 1048，ACTION_EXPR 不得為空。補入有效動作 JSON 及 priorityNo 後可儲存。建議 API 在寫入前回傳欄位錯誤或套用預設值。此例為直接 API 測試，未確認一般畫面會送出缺欄請求。

## 逐案結果

| 案例 | 結果 | 實測摘要 |
|---|---|---|
| AUTH-01 | 通過 | Edge 登入後開量測頁，確認登出再返回，轉到登入頁。重新查詢回傳 403。 |
| AUTH-02 | 未測 | 尚未配置只讀角色。 |
| ORG-01 | 通過 | 改名後樹與量測選單均回傳新名稱。 |
| ORG-02 | 通過 | A1 移至 B 成功，反向移動遭拒，資料庫只有一筆 A1。 |
| ORG-03 | 通過 | 重複帳號被拒，改名後成員表與 KPI 選單一致。 |
| ORG-04 | 未測 | 未設定隔離收信服務，未寄信。 |
| UI-01 | 未測 | 未操作跨頁搜尋。 |
| CAL-01 | 通過 | 60 / 100 × 100 得 60，錯誤公式回傳編譯錯誤，結果為空。 |
| CAL-02 | 部分 | 公式測試回傳 Division by zero，尚未以相同自訂公式寫入量測。 |
| CAL-03 | 部分 | SUM 得 150，AVG 得 50。未驗證重開設定。 |
| CAL-04 | 未測 | 尚未切換自動與手動公式。 |
| KPI-01 | 通過 | Edge 新建頁預設 ALL，資料庫預設一致。K2 改名重讀仍為 MONTH。 |
| KPI-02 | 通過 | AC01 先綁組織與帳號，更新後只剩 B。原案例頁碼已更正。 |
| KPI-03 | 通過 | 停用的 K3 無法寫入，未產生量測或快照。 |
| DAT-01 | 通過 | 六種實際週期皆可寫入，逐一查報表後均產生對應快照。 |
| DAT-02 | 通過 | Edge 驗證 K1 可切換六種週期、K2 鎖定 MONTH。三種非法組合均被 API 拒絕。 |
| DAT-03 | 通過 | 13 月、錯誤格式、缺組織與缺帳號各被拒絕。 |
| DAT-04 | 通過 | 80 重送兩次只有一筆，報表得 80，還原後得 60。 |
| DAT-05 | 通過 | 鎖定後修改、刪除與 CSV 更新均拒絕。解鎖同送 80 仍為 60，再存才為 80。 |
| CSV-01 | 部分 | 一新增一更新成功，中文及逗號完整。以程式定義的表頭造檔，未下載範本。 |
| CSV-02 | 通過 | 預覽辨認重複鍵、錯誤週期與 ALL。整批送出失敗，合法列也未寫入。 |
| CSV-03 | 通過 | 缺欄與空檔遭拒，1000 筆有效，1001 筆超限。 |
| CSV-04 | 部分 | 預覽後鎖定再匯入被拒，使用同一帳號，未驗證不同操作者。 |
| REP-01 | 部分 | 週分數 15，月分數 60、90。ALL 被拒。未核對畫面目標線。 |
| REP-02 | 部分 | A、B 的明細、摘要及實績分別為 60、20，無資料月份回空。尚未檢查圖表清空。 |
| REP-03 | 待確認 | 刪除後舊分數仍進入即時摘要，見 F03。 |
| OKR-01 | 部分 | 兩週期同名目標的清單與階層分別只含各自資料，未檢查編輯畫面。 |
| OKR-02 | 通過 | 權重 1、3 得 65，兩個權重皆零得 50。 |
| OKR-03 | 通過 | 刪最新由 70 回到 30，再刪除剩餘一筆後為空值、進度 0，目標同步。 |
| OKR-04 | 待確認 | 先輸入 3/15 的 70，再補 3/14 的 30，目前 KR 與目標均為 30。確認應採寫入順序或日期。 |
| OKR-05 | 部分 | 快照 39、40、69、70 分別為 BAD、WARNING、WARNING、GOOD。未逐筆核對追蹤欄位。 |
| OKR-06 | 失敗 | 組織及人員篩選各得一個目標，但報表選到最早快照，見 F02。 |
| STR-01 | 部分 | Edge 切換兩工作區，主題選單正確替換。未覆蓋原已選目標的清除。 |
| STR-02 | 通過 | KPI 權重改為 2，OKR 仍為 1，兩個來源 ID 均正確。 |
| STR-03 | 通過 | 快照含各一筆 KPI 和 OKR，分數 60。實績改 77 並重算 KPI 後，策略快照全部欄位不變。 |
| STR-04 | 通過 | 三種缺欄都遭拒，未新增空快照。 |
| ACT-01 | 通過 | 同一計畫依序換四種來源，重讀各只剩新來源及原負責人。 |
| ACT-02 | 通過 | 兩計畫同名項目，第一筆改為 peter 及 CLOSED，第二筆仍為 tester 及 ACTIVE。 |
| ACT-03 | 通過 | 三筆測試資料的逾期筆數由 1 變為 0。 |
| DSH-01 | 待確認 | KPI 與策略均為 60，Action 組織條件有落差，見 F04。 |
| DSH-02 | 未測 | 未模擬網路延遲及快速切換。 |
| INS-01 | 未測 | 未配置模擬 Provider。 |
| INS-02 | 失敗 | 初始化缺表。隔離庫補表後四種來源與指定快照皆可生成，見 F01。 |
| INS-03 | 部分 | 補表後 70 命中 0 筆、69 命中 1 筆，產生 9 筆證據。另見 F05。 |
| INS-04 | 通過 | 重讀狀態依序為 ACCEPTED、RESOLVED，另一筆為 DISMISSED。 |
| INS-05 | 通過 | 修改、接受、完成、重開、忽略與刪除均重讀確認。 |
| INS-06 | 未測 | 未執行模擬 LLM 回應。 |
| INS-07 | 部分 | 依序與並行送出各兩次，兩組皆一成功一拒絕，資料庫各一筆。未從 UI 雙擊。 |

## 第二輪修正與複測

2026-12-31，Codex，4c3e456 加工作區修正。沿用首輪環境，以新版安裝檔建立 aud01_retest，再載入首輪隔離庫的 OKR、組織及帳號資料。

| 案例 | 修正與複測 | 結果 |
|---|---|---|
| INS-02 / F01 | 空庫匯入 mdscore.sql，findPage 回查無資料。對 O3 執行 generateOkr 新增 6 筆，重查 6 筆，再送更新 6 筆。另於空庫執行 [升級腳本](upgrade_md_performance_signal.sql) 成功，在已有表的庫重跑仍保留 6 筆。 | 缺表修復通過，其他來源本輪未重跑 |
| OKR-06 / F02 | C1 的 O3 查 hierarchy，不指定日期及指定 2026-03-23 均取 03-23 的 70，截止 03-22 取 69，截止 03-14 無快照。策略報表同步修正排序。 | 階層 API 通過，策略報表未單獨複測 |
| OKR-05 | 分頁排序會去掉欄位內空白，故清單單按期間降冪。findPage 查 O3 依序取得 03-23 至 03-20，逐筆 findSnapshotDetail 取 calculationTrace 的 checkinOid，連回 K5 的回報日期與進度，70 GOOD、69 WARNING、40 WARNING、39 BAD 均吻合。 | API 和 SQL 通過 |
| INS-03 / F05 | save 省略 actionExpr 或送三個空格，均成功儲存並回傳空 JSON 物件。新增與修改共用預設值。 | 新增通過，未重測修改與完整 Evidence 流程 |
| DSH-02 / F06 | Node 執行頁面查詢函式，模擬 B 空結果先回、A 含資料後回。修正前 A 覆蓋 B。加入查詢序號後，儀表板及五組清單維持空結果，清除條件後舊回應也未回填。Vue SFC 編譯通過。 | 部分，未做瀏覽器端驗收 |

PeriodKeyUtilsTest 和 DatabasePasswordJasyptTest 共 6 項全數通過，Maven 打包成功。F03、F04 與 OKR-04 仍待產品規則確認。

## 第三輪 Insight 與 LLM 複測

2026-12-31，Codex，4c3e456 加工作區修正。沿用 aud01_retest，Playwright API 搭配本機 HTTP 模擬服務與假金鑰，沒有呼叫外部模型。

| 案例 | 實測結果 | 判定 |
|---|---|---|
| INS-03 | AUD01-LT70 條件為 {"scoreValueLt":70}。O3 的 03-23 指定 RESOLVED，03-22 指定 OPEN，兩次均選到 1 筆 Signal 和 1 條規則。70 命中 0 筆，69 命中 1 筆。010/04 findPage 的 Insight 經 signalOid 對應 03-22 的 69，010/05 findEvidenceList 的 8 筆皆指向該 Insight。 | 通過 |
| INS-01 | OPENAI 和 GEMINI 各測 200、503、逾時，兩次逾時分別為 15005、15003 ms。Provider 及執行紀錄清單和後端測試日誌皆未找到完整假金鑰。 | API 通過，畫面待驗 |
| INS-06 / F07 | 兩種模型回傳空白或空陣列時，原先皆新增建議且紀錄為 SUCCESS。修正後只接受非空白字串。無啟用 Provider、HTTP 503、缺文字、空白或空陣列均拒絕。兩次正常回應使建議從 6 增至 8，新增成功紀錄 2 筆。8 筆 KPI 與 10 筆 OKR 快照與基準庫逐列相同。 | 通過 |

F07 回歸測試見 [LlmGenerationTextTest](../app/src/test/java/org/qifu/md/logic/impl/LlmGenerationTextTest.java)。搭配 PeriodKeyUtilsTest、DatabasePasswordJasyptTest 共 8 項全數通過，Maven 離線打包成功。

另觀察到生成 HTTP 503 時，失敗紀錄與主交易一同回滾。缺文字時也沒有生成失敗紀錄。連線測試的失敗紀錄則可查詢。INS-06 僅要求成功時有執行紀錄，失敗紀錄保留需求待確認。

## 第四輪計分與 CSV 複測

2026-12-31，Codex，4c3e456 加工作區修正。以首輪隔離庫複製 aud01_round4，使用 Playwright API、MariaDB 及 Java 21。各項均從 API 操作，未驗證畫面。

| 案例 | 實測結果 | 判定 |
|---|---|---|
| CAL-02 / F08 | AUD01K1 手動公式 AUD01DIV 為實績除以目標乘 100。2026-07 實績 60、目標 100 得 60。原先改目標為 0 可寫入，公式測試報 Division by zero，reportQuery 卻回 HTTP 500。修正後既有異常資料回 N 及 KPI AUD01K1: Division by zero，沒有分數。還原目標 100 後再送 0 被拒，SQL 確認目標 100、實績與分數 60。CSV 零目標預覽遭拒，AUD01K2 的內建防除零公式仍可存 0。 | 通過 |
| CAL-03 | 取 supportedMethods 的 SUM、AVG 表達式，分別建立自訂 AUD01SUM 和 AUD01AVG。20、40、90 儲存前及 load 後各得 150 和 50，表達式一致。 | 通過 |
| CAL-04 | 隔離庫停用同條件規則，經 002/03 建立 AUD01RULE，003/01 推薦命中。目標 100、實績 125，10 月 AUTO 快照追蹤 BIGGER_IS_BETTER_LINEAR 得 100，11 月 MANUAL 追蹤 AUD01DIV 得 125。 | 通過 |
| CSV-01 | GET downloadImportTemplate 回 200，採下載檔含 BOM 表頭。預覽後 A001 七月仍為 60，九月無資料。匯入後兩筆目標 100、實績 85 和 95，組織正確、來源 IMPORT、備註均為「中文,備註」。 | 通過 |
| CSV-04 | admin 預覽一月更新至 85，aud01lock 另開工作階段鎖定 60。admin 匯入回 E 要求重新預覽，重讀仍為 60、鎖定 Y。原版及修正後皆通過。另測解鎖同送目標 0 和實績 85 只解鎖，實績仍 60。 | 通過 |

F08 新增 [KpiZeroTargetTest](../app/src/test/java/org/qifu/md/logic/impl/KpiZeroTargetTest.java)，連同 PeriodKeyUtilsTest、DatabasePasswordJasyptTest、LlmGenerationTextTest 共 10 項通過，離線打包成功。未修改既有歷史快照。

## 第五輪權限、密碼、瀏覽器與行動追溯

2026-12-31，Codex，4c3e456 加工作區修正。使用隔離庫 aud01_round4、Playwright API、無頭 Edge、Nuxt 正式建置版本與本機 SMTP。以下各項通過，補齊前四輪尚未覆蓋的步驟。

| 案例 | 重現與複測 |
|---|---|
| AUTH-02 | 只設定帳號角色及選單時查寫皆拒。PROG002D0001 加入 MD_PROG004D0001Q 的 CONTROLLER 權限，002/03 設定 aud01test／testrole 及選單後重新登入。loadByKey 得 60，saveOrUpdate 改 61 回 no authorize，重查與 SQL 均為 60。 |
| ORG-04 | 001/02 寄送至本機測試信箱，以未登入工作階段使用信中連結。validate 由 true 變 false，第二次 complete 回 E，舊密碼登入 401、新密碼 200，USED_FLAG 為 Y。 |
| UI-01 / F10 | 組織、KPI、計畫分別 17、15、14 筆。原先末頁搜尋 AUD01PAGE12 仍送第二頁，清除後未查詢。修正後三頁都依序送出頁碼 1、2、1、1，搜尋顯示唯一一筆，清除後恢復各自總數。 |
| REP-01 | Edge 查 AUD01K1 組織 A 一、二月，trend 和 targetActual 分別對應 60、90，圖上的兩根目標柱均為 100。週報與 ALL 拒絕結果見首輪。 |
| REP-02 / F09 | 組織 B 一月只有 20，六月無資料，圖表清空。原先快速切換時 A 明細完成後會用 B 的條件查圖表。修正後整次查詢固定條件並忽略過期回應。以 Edge 延後 A，B 的 20 先回、A 的 60 後回，選值與頁面文字維持 B。報表失敗也不再繼續載入舊快照圖表。 |
| OKR-01 | Edge 分別開啟同名 O1 的編輯頁，C1 顯示代碼 O1，C2 顯示 O5。 |
| STR-01 | Edge 在策略連結新增頁選定工作區、主題及目標，再切換工作區，兩個下層欄位皆回到 all。選新主題後只有新目標可選。 |
| DSH-02 | Edge 攔截並延遲第一個 dashboard 回應，空組織先回 0 筆，原組織後回 1 筆。畫面選值和文字不變，Snapshots 仍為 0。 |
| INS-01 | Edge 開啟 OPENAI 和 GEMINI 測試設定，皆顯示遮罩，密碼欄長度 0，頁面未出現完整假金鑰。連線與逾時見第三輪。 |
| INS-07 / F11 | Edge 雙擊 AUD01-Dbl5 只送一次建立請求，行動由 7 筆增至 8 筆。查庫發現原關聯只指向 Insight，無法唯一追溯同一 Insight 的多筆建議。新增 ACTION_ITEM_OID，建立前鎖定建議列。兩個工作階段同送 AUD01TRACE1798701727260，一成功一拒絕，SQL 只查到一筆行動。編輯時送空關聯及 N 後重讀仍為 Y 且行動 OID 一致，再送仍拒絕。 |

既有環境部署 F11 前執行 [建議與行動關聯升級腳本](upgrade_recommendation_action.sql)。舊建議缺少可靠對應時保留空值，既有建立旗標仍有效。已在隔離舊庫套用，另於空庫 aud01_final5 匯入 mdscore.sql 後重跑升級腳本成功。前端 npm run build 成功，後端沿用第四輪四個測試類別，10 項通過並打包成功。

## 第六輪　2026-12-31 業務規則確認與複測

Codex，4c3e456 加工作區修正。使用 MariaDB 隔離庫 aud01_rules 與 aud01_rules_empty、Java 21、Playwright API 和無頭 Edge。保留前五輪的原始觀察。

| 案例 | 複測與證據 | 結果 |
|---|---|---|
| REP-03 / F03 | AUD01K1、A001 的一月 60 和二月 90 平均為 75。刪除二月後，摘要、趨勢、目標實績只剩一月 60，二月 Dashboard KPI 為 0 筆。舊快照保留 90 且 IS_VALID=N，原 Signal 結案，直接指定失效快照生成遭拒，評估讀取 0 筆。重填 85 並計分後僅一筆二月有效分數，平均 72.5。 | 通過 |
| OKR-04 | 升級後 K6 與 O4 現值由 30 回到 70。3/14、3/15 的快照明細和階層 KR 各為 30、70。另先報 3/28 的 90 再補 3/25 的 40，現值仍 90，刪除後依序回到 40、70。同日先報 10、後報 20，刪除後回到 10。O1 兩個 KR 權重 1、3，補登後 3/23、3/27 快照為 75、45，刪除補登後為 65、35，全部還原後為 65。 | 通過 |
| DSH-01 / F04 | 2026-01 A001、B001、無資料組織的 KPI 和策略分數分別為 60、20、0。A001 有 1 筆逾期行動，其他兩組均為 0，與 008/05 一致。Edge 核對選值、卡片及警示，清除後組織欄位重置。三月 A001 的 OKR 平均為 65。A、B 同工作區同期快照時間分別為 18:25:34、18:25:30，13:15:42 的舊快照仍獨立保留。 | 通過 |

額外驗證一月量測刪除後，已存策略快照仍為 60。使用者明確重新生成時，沒有分數的連結仍可見，但不計入有效來源數與平均。無評分來源時不納入 Dashboard 策略分數及警示，B001 的快照仍為 20。

前端 npm run build 成功。後端 OkrProgressTest、KpiZeroTargetTest、PeriodKeyUtilsTest、DatabasePasswordJasyptTest、LlmGenerationTextTest 共 13 項通過，Maven 離線打包成功。

### 部署與資料相容性

新安裝匯入 [mdscore.sql](mdscore.sql)。既有環境若尚未執行前幾輪升級，先套用 [Signal 表](upgrade_md_performance_signal.sql) 和 [建議行動關聯](upgrade_recommendation_action.sql)。在暫停寫入期間，依序套用以下兩份腳本，再啟用新版應用程式。兩份均已在空庫和既有測試庫重跑驗證。

1. [快照有效性與策略範圍](upgrade_snapshot_scope.sql) 將找不到同鍵量測的 KPI 快照標為無效。刪除後重新輸入並計分會建立新的有效快照。既有策略快照無法可靠還原來源組織，標為 LEGACY，仍可在 007/05 查閱。要納入特定組織的統計，請按該組織重新生成。相同工作區、期間與範圍再次生成會更新該範圍的快照。
2. [OKR 現值校正](upgrade_okr_checkin.sql) 依回報日、建立時間、OID 由新至舊選取，校正有回報的 KR 和所屬目標現值。舊系統未保存各期權重版本，升級不批次覆寫既有歷史快照。現有 Check-in 提供新增與刪除，改值採刪除後重登。兩種操作均重算異動日到該 KR 下次回報日前的受影響快照，使用有效 KR 與目前權重。
