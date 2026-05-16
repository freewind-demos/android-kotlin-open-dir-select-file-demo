# android-kotlin-open-dir-select-file-demo

流程：

1. 先点“选择文件”
2. 选中任意文档 provider 暴露的文件
3. 再点“打开目录并定位文件，并选择文件”

实现说明：

1. Android 无公开统一 API 保证“打开系统文件管理器后自动高亮某文件”
2. 当前 demo 基于 SAF `ACTION_OPEN_DOCUMENT` + `DocumentsContract.EXTRA_INITIAL_URI`
3. 能力上限：
   - 最好情况：系统/文档 provider 直接落到该文件
   - 常见情况：落到该文件所在目录
   - 差情况：provider 忽略初始 URI，只打开文件选择器

因此此 demo 的目标不是“强制选中”，而是“用公开 API 尽量把用户带到目标文件附近”。

为什么拿不到真实路径：

1. 系统 `File Selector` / SAF 选完后，app 通常拿到的是 `content://...` 形式的 `Uri`，不是稳定真实文件路径
2. `Uri` 只保证 app 可通过 `ContentResolver` 读取内容，不保证暴露原始磁盘绝对路径
3. 很多 provider 底层不是“本地单一路径模型”，而是“内容提供者模型”；对 app 来说，它只暴露文档 id / 媒体 id
4. 文档类有时还能拿到类似 `primary:Download/demo.txt` 的 `documentId`，可以勉强反推父目录
5. 图片 / 媒体类常只给类似 `image:39` 这种 provider 内部 id，拿不到 `/storage/emulated/0/...` 这类真实路径，也无法稳定反推父目录
6. 老的 `_data` / `DATA` 列方案在现代 Android 上不可靠，很多版本 / provider 不再保证可用

因此这个 demo 的实现策略是：

1. 先保存 `Uri`
2. 尽量从 `documentId` 推目录信息
3. 若推不出来，就把原 `Uri` 作为 `EXTRA_INITIAL_URI` 交给系统
4. 目标是“不崩溃 + 尽量定位”，不是“稳定拿真实路径 + 稳定选中父目录中的文件”
