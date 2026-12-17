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
const allPhotos = [...covers, ...extraPhotos];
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
  if (/好奇|灵感|创造/.test(title)) return ["anime-campus"];
  if (/阅读|知识体系/.test(title)) return ["anime-library"];
  if (/城市|建筑|空间|可持续/.test(title))
    return ["architecture", "architecture-sun", "study-hall"];
  if (/人工智能|数据|编程|科技|计算机|开源|科学/.test(title))
    return ["technology", "code-desk", "auditorium-wood"];
  if (/研究|知识|学术/.test(title))
    return ["library", "library-cozy", "study-hall"];
  if (/设计|分享|产品|表达/.test(title))
    return ["notebook", "notebook-sun", "sketch-process"];
  return (
    {
      科技前沿: ["technology", "code-desk", "auditorium-wood"],
      人文艺术: ["architecture", "architecture-sun", "library-cozy"],
      职业成长: ["notebook", "sketch-process", "study-hall"],
      学术研究: ["library", "library-cozy", "anime-library"],
    }[category] || ["study-hall", "lecture-hall"]
  );
}
export function pickCover(key, category, title = "") {
  if (key && key !== "auto" && photoByKey[key]) return photoByKey[key];
  const pool = autoPool(category, title);
  return photoByKey[pool[stableIndex(title, pool.length)]];
}
