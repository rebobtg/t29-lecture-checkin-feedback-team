import technology from "../assets/photos/technology.webp";
import architecture from "../assets/photos/architecture.webp";
import notebook from "../assets/photos/notebook.webp";
import library from "../assets/photos/library.webp";
import hall from "../assets/photos/stage-hall.webp";
import auditoriumWood from "../assets/photos/auditorium-wood.webp";
import studyHall from "../assets/photos/study-hall.webp";
import libraryCozy from "../assets/photos/library-cozy.webp";
import sketchProcess from "../assets/photos/sketch-process.webp";
import architectureSun from "../assets/photos/architecture-sun.webp";
import notebookSun from "../assets/photos/notebook-sun.webp";
import codeDesk from "../assets/photos/code-desk.webp";
import animeLibrary from "../assets/illustrations/anime-library.webp";
import animeCampus from "../assets/illustrations/anime-campus.webp";
import eventAudience from "../assets/photos/campus-events/audience.webp";
import campusArchitecture from "../assets/photos/campus-events/campus-architecture.webp";
import campusSeminar from "../assets/photos/campus-events/campus-seminar.webp";
import designWorkshop from "../assets/photos/campus-events/design-workshop.webp";
import gallery from "../assets/photos/campus-events/gallery.webp";
import labDemo from "../assets/photos/campus-events/lab-demo.webp";
import libraryStudy from "../assets/photos/campus-events/library-study.webp";
import roundtable from "../assets/photos/campus-events/roundtable.webp";
import techTalk from "../assets/photos/campus-events/tech-talk.webp";

// These five keys are persisted by the backend. Keep them stable for existing lectures.
export const covers = [
  {
    key: "technology",
    label: "科技探索",
    src: technology,
    width: 640,
    height: 426,
  },
  {
    key: "architecture",
    label: "城市与空间",
    src: architecture,
    width: 406,
    height: 640,
  },
  {
    key: "notebook",
    label: "表达与创作",
    src: notebook,
    width: 640,
    height: 427,
  },
  {
    key: "library",
    label: "阅读与研究",
    src: library,
    width: 480,
    height: 640,
  },
  {
    key: "lecture-hall",
    label: "讲堂空间",
    src: hall,
    width: 1000,
    height: 654,
  },
];
const extraPhotos = [
  { key: "auditorium-wood", src: auditoriumWood, width: 1000, height: 667 },
  { key: "study-hall", src: studyHall, width: 1000, height: 559 },
  { key: "library-cozy", src: libraryCozy, width: 1000, height: 667 },
  { key: "sketch-process", src: sketchProcess, width: 1000, height: 667 },
  { key: "architecture-sun", src: architectureSun, width: 1000, height: 1333 },
  { key: "notebook-sun", src: notebookSun, width: 1000, height: 1500 },
  { key: "code-desk", src: codeDesk, width: 1000, height: 667 },
  { key: "anime-library", src: animeLibrary, width: 1672, height: 941 },
  { key: "anime-campus", src: animeCampus, width: 1672, height: 941 },
];
const eventPhotos = [
  { key: "event-audience", src: eventAudience, width: 1400, height: 788 },
  {
    key: "campus-architecture",
    src: campusArchitecture,
    width: 1200,
    height: 800,
  },
  { key: "campus-seminar", src: campusSeminar, width: 1200, height: 675 },
  { key: "design-workshop", src: designWorkshop, width: 1200, height: 675 },
  { key: "event-gallery", src: gallery, width: 1200, height: 795 },
  { key: "lab-demo", src: labDemo, width: 720, height: 1080 },
  { key: "library-study", src: libraryStudy, width: 1200, height: 800 },
  { key: "roundtable", src: roundtable, width: 1200, height: 800 },
  { key: "tech-talk", src: techTalk, width: 1200, height: 782 },
];
const allPhotos = [...covers, ...extraPhotos, ...eventPhotos];
const photoByKey = Object.fromEntries(
  allPhotos.map((photo) => [photo.key, photo]),
);

function stableIndex(title, count) {
  let hash = 0;
  for (const character of title)
    hash = (hash * 31 + character.codePointAt(0)) >>> 0;
  return hash % count;
}

function autoPool(category, title) {
  if (/交汇|跨学科|圆桌/.test(title)) return ["roundtable"];
  if (/职业|就业|实习/.test(title)) return ["event-audience"];
  if (/城市|建筑|空间/.test(title)) return ["campus-architecture"];
  if (/阅读|知识体系/.test(title)) return ["library-study"];
  if (/产品|原型|开源|工作坊/.test(title)) return ["design-workshop"];
  if (/实验|科学方法|显微/.test(title)) return ["lab-demo"];
  if (/人工智能|编程|计算机|算法|数据|科技/.test(title)) return ["tech-talk"];
  if (/设计|展览|艺术/.test(title)) return ["event-gallery"];
  if (/研究|学术|表达/.test(title)) return ["campus-seminar"];
  return (
    {
      科技前沿: ["tech-talk", "lab-demo", "design-workshop"],
      人文艺术: ["event-gallery", "campus-architecture", "design-workshop"],
      职业成长: ["event-audience", "roundtable", "campus-seminar"],
      学术研究: ["campus-seminar", "library-study", "lab-demo"],
    }[category] || ["event-audience", "campus-seminar"]
  );
}
export function pickCover(key, category, title = "") {
  if (key && key !== "auto" && photoByKey[key]) return photoByKey[key];
  const pool = autoPool(category, title);
  return photoByKey[pool[stableIndex(title, pool.length)]];
}
