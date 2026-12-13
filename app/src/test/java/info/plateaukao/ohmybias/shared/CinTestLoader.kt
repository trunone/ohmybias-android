package info.plateaukao.ohmybias.shared

import java.io.File
import java.util.UUID

/// 測試用：把 .cin 編成暫存 CINM .bin 再載入（App 執行期已不再編譯 .cin）。
fun CINTable.loadCin(cinPath: String): CINTable {
    val tmp = File(System.getProperty("java.io.tmpdir") ?: "/tmp", "cin_" + UUID.randomUUID() + ".bin")
    try {
        CINCompiler.compile(cinPath, tmp.path)
        loadBinFile(tmp.path)
    } finally {
        tmp.delete()
    }
    return this
}
