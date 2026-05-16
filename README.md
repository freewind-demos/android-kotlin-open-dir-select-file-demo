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
