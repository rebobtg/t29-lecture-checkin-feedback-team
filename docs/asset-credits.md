# 主题摄影来源与授权

本轮四张照片下载自各作品官方 Unsplash 页面所链接的原图服务，用作教学项目的主题配图。作品页标注免费适用 Unsplash License；[官方授权](https://unsplash.com/license)允许下载、使用、修改与随作品分发。保留以下来源便于复核。照片没有被用来冒充项目真实场地或活动记录。

| 本地文件 | 摄影师 | 官方作品页 |
|---|---|---|
| frontend/src/assets/photos/notebook.jpg | Clay Banks | [Open notebook with pen and pencils on desk](https://unsplash.com/photos/open-notebook-with-pen-and-pencils-on-desk-n9AaeihA9HI) |
| frontend/src/assets/photos/architecture.jpg | Scott Webb | [Gray concrete stair during day time](https://unsplash.com/photos/gray-concrete-stair-during-day-time--WwGlaPd2sY) |
| frontend/src/assets/photos/library.jpg | Jason Leung | [A library aisle with bookshelves and sunlight through window](https://unsplash.com/photos/a-library-aisle-with-bookshelves-and-sunlight-through-window-xmeRBPunJR8) |
| frontend/src/assets/photos/technology.jpg | Jorge Salvador | [Black and white circuit board](https://unsplash.com/photos/black-and-white-circuit-board-vruAZdZzQR0) |

图片下载尺寸为 900px 宽 JPEG，由 CSS 在不同容器内裁切显示，原图片文件没有合成或重绘。4 张合计约 764KB，实际部署全部从自己的前端服务器加载，不依赖外链。页面按讲座主题选择配图；无匹配主题时使用分类默认图；文件加载失败时显示中性分类占位。

此前讲座厅主视觉 `frontend/src/assets/lecture-hall.png` 是通用配图。图标来自 Lucide 开源包，来源记录见前端锁定依赖。

## v0.5 交付尺寸

从以上已有素材生成同名 WebP。讲座厅约 73.7 KB，四张主题图合计约 129.6 KB，五张图共约 203.3 KB（十进制）。原图保留作为素材来源，运行构建引用 WebP。讲堂配图描绘虚构场景。每场讲座使用内置封面。

## v0.6 标题字体

新增 `frontend/src/assets/fonts/editorial-sc.woff2`，为 [Google Fonts 的 Noto Serif SC](https://fonts.google.com/noto/specimen/Noto+Serif+SC) 中文标题所需字形子集，约33.6KB，随前端构建本地加载。字体遵循 [SIL Open Font License 1.1](https://openfontlicense.org/open-font-license-official-text/)，许可证副本见 `frontend/src/assets/fonts/OFL-NotoSerifSC.txt`，生成记录见同目录 `source.json`。不向访客浏览器请求第三方字体服务；缺失字形由本机中文衬线字体回退。

## v0.7 主题图片与原创插画

为减少讲座封面重复，新增八张经过人工挑选和检查的 Pexels 摄影。图片以 WebP 保存到 `frontend/src/assets/photos/`，随前端构建本地提供。作品均用作模拟讲座的主题氛围图，不代表真实讲者、真实校园场地或实际活动记录。使用依据为 [Pexels 官方许可](https://www.pexels.com/license/)；以下保留逐张作品页和摄影师，便于老师和组员复核。

| 本地文件（均位于 `frontend/src/assets/photos/`） | 摄影师 | 官方作品页 |
|---|---|---|
| `auditorium-wood.webp` | Budget Bizar | [Empty Auditorium with Wooden Seats](https://www.pexels.com/photo/empty-auditorium-with-wooden-seats-34991640/) |
| `study-hall.webp` | Lucas Paterson | [Tables and Chairs in Empty Hall](https://www.pexels.com/photo/tables-and-chairs-in-empty-hall-17154532/) |
| `library-cozy.webp` | Sami TÜRK | [Cozy Library Interior](https://www.pexels.com/photo/cozy-library-interior-with-open-books-on-table-34084875/) |
| `sketch-process.webp` | Czapp Árpád | [Hands Drawing on Paper](https://www.pexels.com/photo/hands-drawing-on-paper-17062260/) |
| `stage-hall.webp` | Asia Culture Center | [Empty Concert Hall with Rows of Chairs](https://www.pexels.com/photo/empty-concert-hall-with-rows-of-chairs-5026349/) |
| `architecture-sun.webp` | Евгений Шухман | [A Modern Building with Open Staircase](https://www.pexels.com/photo/a-modern-building-with-open-staircase-18688127/) |
| `notebook-sun.webp` | Taiye Salawu | [Open Notebook with Pen on Sunlit Desk](https://www.pexels.com/photo/open-notebook-with-pen-on-sunlit-desk-38041128/) |
| `code-desk.webp` | Daniil Komov | [Modern Laptop on Wooden Desk](https://www.pexels.com/photo/modern-laptop-on-wooden-desk-with-code-displayed-34803994/) |

两张水彩插画分别位于 `frontend/src/assets/illustrations/anime-campus.webp` 与 `frontend/src/assets/illustrations/anime-library.webp`，描绘虚构的校园讲堂和图书馆场景。v0.7 页面使用主题摄影与这两张插画。

## 知会公告板封面

以下照片存放在 `frontend/src/assets/photos/campus-events/`，供自动封面按讲座主题选用。

| 本地文件 | 摄影师 | 作品页 |
|---|---|---|
| `audience.webp` | Marwen Larafa | [讲台与观众全景](https://unsplash.com/photos/speaker-presenting-to-a-large-audience-in-an-auditorium-qzO9a6oQ8AM) |
| `campus-architecture.webp` | Raymond Yeung | [香港中文大学校园建筑](https://unsplash.com/photos/modern-building-with-people-walking-outside-sA5l7DimlqY) |
| `campus-seminar.webp` | Vitaly Gariev | [讲堂里的学生讨论](https://unsplash.com/photos/students-talking-and-studying-in-a-lecture-hall-wAgfqXpYqug) |
| `design-workshop.webp` | Vitaly Gariev | [团队工作坊](https://unsplash.com/photos/team-collaborating-with-sticky-notes-on-glass-wall-TSyD0nGc0Bs) |
| `gallery.webp` | Alexander Zvir | [摄影展览现场](https://unsplash.com/photos/people-viewing-photographs-in-art-gallery-C2D18toXyhs) |
| `lab-demo.webp` | ThisisEngineering | [显微镜实验](https://unsplash.com/photos/microscope-with-petri-dish-in-laboratory-bcqDxjddPGk) |
| `library-study.webp` | Ilia Bronskiy | [大学图书馆](https://unsplash.com/photos/a-library-filled-with-lots-of-books-and-people-sitting-at-tables-gdZ9GPNi_VM) |
| `roundtable.webp` | The Executive Group | [圆桌讨论](https://unsplash.com/photos/a-panel-discussion-is-taking-place-in-front-of-an-audience-_AN5hrsJbgE) |
| `tech-talk.webp` | Carlos Gil | [科技主题演讲](https://unsplash.com/photos/speaker-presenting-on-stage-to-an-audience-AsxOJcsaR4g) |
