<template>
  <svg
    class="broadcast-art"
    viewBox="0 0 320 138"
    fill="none"
    aria-hidden="true"
    focusable="false"
  >
    <defs>
      <pattern
        id="screen-dots"
        width="9"
        height="9"
        patternUnits="userSpaceOnUse"
      >
        <circle cx="3" cy="3" r="1.5" fill="black" />
      </pattern>
      <pattern
        id="screen-lines"
        width="8"
        height="8"
        patternUnits="userSpaceOnUse"
        patternTransform="rotate(35)"
      >
        <path d="M1 0v8" stroke="black" stroke-width="2" />
      </pattern>
      <filter id="print-grain" x="0" y="0" width="100%" height="100%">
        <feTurbulence
          type="fractalNoise"
          baseFrequency=".72"
          numOctaves="2"
          stitchTiles="stitch"
        />
        <feColorMatrix type="saturate" values="0" />
      </filter>
      <clipPath id="disc"><circle cx="170" cy="70" r="56" /></clipPath>
    </defs>
    <path d="M67 12h102v68H67z" fill="url(#screen-dots)" />
    <path d="M172 91h101v38H172z" fill="url(#screen-lines)" />
    <g stroke="#000" stroke-width="3" stroke-linejoin="round">
      <path
        d="M4 89c24-47 55 48 79 3 17-33-59-33-36 2s55 37 95 1"
        stroke-linecap="round"
      />
      <circle cx="170" cy="70" r="58" fill="var(--neo-yellow)" />
      <rect
        width="320"
        height="138"
        opacity=".19"
        filter="url(#print-grain)"
        clip-path="url(#disc)"
      />
      <circle cx="170" cy="70" r="48" stroke-dasharray="2 6" stroke-width="2" />
      <g transform="rotate(40 165 71)">
        <path d="M148 67h36l-9 78h-18Z" fill="#000" />
        <path d="M142 64h36l-9 78h-18Z" fill="var(--neo-blue)" />
        <path d="M146 92h13m-12 6h8m-3 30h18" />
        <rect x="133" y="8" width="64" height="75" rx="32" fill="#000" />
        <rect
          x="128"
          y="5"
          width="64"
          height="75"
          rx="32"
          fill="var(--neo-pink)"
        />
        <path d="M129 30h62m-63 10h64m-64 10h64m-60 10h56" />
      </g>
      <path
        d="m241 5 6 25 24 5-24 5-6 26-6-26-24-5 24-5Z"
        fill="var(--neo-lime)"
      />
      <path
        d="m94 59 5 16 15 4-15 4-5 16-4-16-16-4 16-4Z"
        fill="var(--neo-purple)"
      />
      <path d="m270 63 24-11m-23 22 35 2m-39 7 21 12" stroke-width="4" />
    </g>
  </svg>
</template>
