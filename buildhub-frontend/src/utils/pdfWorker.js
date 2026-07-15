import { pdfjs } from "react-pdf";

// react-pdf s'appuie sur pdf.js, qui execute le parsing dans un Web Worker.
// On pointe vers le worker servi depuis unpkg (CDN) pour eviter d'avoir a
// gerer manuellement la copie de l'asset worker dans le build Vite.
pdfjs.GlobalWorkerOptions.workerSrc = `https://unpkg.com/pdfjs-dist@${pdfjs.version}/build/pdf.worker.min.mjs`;
