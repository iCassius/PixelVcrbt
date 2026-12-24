# 项目约定

- README 保持当前精简风格；功能边界用短句和参数列表，不扩写技术细节。
- 修改 README 前先同步远端，保留用户编辑；详细验证记录放在 docs。
- LSPosed 作用域仅限 Google Dialer；状态页不申请 Root。
- 本目录仅维护 LSPosed 彩铃模块；../PixelIMS 是独立 KernelSU 项目，不随本模块修改。
- 功能开关、配置检测和实时连接分别表达；未连接不能写成未生效。
- 作者和 Git 提交身份使用 iCassius。

## Release 说明

- 行文参考 [3.1.1](https://github.com/Xposed-Modules-Repo/io.github.icassius.pixelvcrbt/releases/tag/21-3.1.1)，使用简短条目，客观描述本版变更与适用范围；必要时补充一句升级操作。
- 使用自然、直接的中文，避免“不把……”这类否定式自我解释、口号和开发过程叙述。
- 只写与本版相关的信息，省略重复背景和无关实现细节。
- Release 正文只保留 changelog 和范围，不列测试项目、测试数量、CI、签名或摘要核验过程；相关证据放在独立验证文档。
