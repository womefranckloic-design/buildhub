import { useEffect, useState } from "react";
import { Document, Page } from "react-pdf";
import "../../utils/pdfWorker";
import Spinner from "./Spinner";

function VisionneusePdf({ url, label }) {
  const [nbPages, setNbPages] = useState(null);
  const [pageActuelle, setPageActuelle] = useState(1);

  return (
    <div className="card overflow-hidden">
      <div className="border-b border-ink-900/10 bg-paper-100 px-3 py-2">
        <p className="eyebrow">{label}</p>
      </div>
      <div className="flex justify-center bg-ink-900/5 p-3">
        <Document
          file={url}
          onLoadSuccess={({ numPages }) => setNbPages(numPages)}
          loading={<Spinner className="my-10 h-6 w-6" />}
          error={<p className="my-10 text-sm text-signal-red">Impossible d'afficher ce PDF.</p>}
        >
          <Page pageNumber={pageActuelle} width={340} />
        </Document>
      </div>
      {nbPages > 1 && (
        <div className="flex items-center justify-center gap-3 border-t border-ink-900/10 py-2 text-xs text-ink-500">
          <button
            className="btn-ghost px-2 py-1"
            disabled={pageActuelle <= 1}
            onClick={() => setPageActuelle((p) => p - 1)}
          >
            ← Page précédente
          </button>
          <span className="font-mono">{pageActuelle} / {nbPages}</span>
          <button
            className="btn-ghost px-2 py-1"
            disabled={pageActuelle >= nbPages}
            onClick={() => setPageActuelle((p) => p + 1)}
          >
            Page suivante →
          </button>
        </div>
      )}
    </div>
  );
}

/**
 * Diff visuel reel, cote a cote, pour les documents PDF. Pour les formats
 * CAO/BIM (DWG, RVT, IFC), un rendu web fiable necessite un moteur dedie
 * (ex. Autodesk Platform Services) : voir la note affichee par l'appelant.
 */
export default function PdfDiffViewer({ urlBase, urlProposee }) {
  return (
    <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
      <VisionneusePdf url={urlBase} label="Version de base" />
      <VisionneusePdf url={urlProposee} label="Version proposée" />
    </div>
  );
}
