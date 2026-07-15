export default function BlueprintPreview() {
  return (
    <svg viewBox="0 0 560 420" className="w-full max-w-lg" role="img" aria-label="Aperçu d'un plan avec une révision commentée">
      <defs>
        <pattern id="bp-grid" width="20" height="20" patternUnits="userSpaceOnUse">
          <path d="M 20 0 L 0 0 0 20" fill="none" stroke="#3E7CB1" strokeOpacity="0.18" strokeWidth="1" />
        </pattern>
      </defs>

      <rect x="0" y="0" width="560" height="420" rx="12" fill="#14283D" />
      <rect x="0" y="0" width="560" height="420" rx="12" fill="url(#bp-grid)" />

      {/* Cadre du plan */}
      <rect x="36" y="36" width="488" height="348" fill="none" stroke="#8FB8D9" strokeWidth="1.5" />

      {/* Murs / pièces */}
      <g stroke="#DCEAF5" strokeWidth="2" fill="none">
        <rect x="70" y="70" width="200" height="140" />
        <rect x="270" y="70" width="150" height="140" />
        <rect x="70" y="210" width="350" height="120" />
        <line x1="420" y1="70" x2="420" y2="330" />
        <line x1="270" y1="70" x2="270" y2="210" />
      </g>
      <g fontFamily="'IBM Plex Mono', monospace" fontSize="10" fill="#8FB8D9">
        <text x="150" y="145">CHAMBRE 01</text>
        <text x="310" y="145">SDB</text>
        <text x="220" y="275">SÉJOUR</text>
      </g>

      {/* Zone modifiée (revision proposée) */}
      <rect x="270" y="70" width="150" height="140" fill="#E8A33D" fillOpacity="0.18" stroke="#E8A33D" strokeWidth="2" strokeDasharray="6,4" />

      {/* Pin de commentaire */}
      <g transform="translate(430,60)">
        <circle cx="0" cy="0" r="11" fill="#E8A33D" />
        <text x="0" y="4" textAnchor="middle" fontFamily="'IBM Plex Mono', monospace" fontSize="11" fontWeight="700" fill="#14283D">1</text>
      </g>

      {/* Carte de commentaire */}
      <g transform="translate(300,250)">
        <rect x="0" y="0" width="220" height="86" rx="8" fill="#F5F3ED" />
        <text x="14" y="22" fontFamily="'Space Grotesk', sans-serif" fontSize="12" fontWeight="600" fill="#14283D">Aïcha (Contrôleur technique)</text>
        <text x="14" y="42" fontFamily="'IBM Plex Sans', sans-serif" fontSize="11" fill="#3A4250">Décaler la cloison SDB de</text>
        <text x="14" y="57" fontFamily="'IBM Plex Sans', sans-serif" fontSize="11" fill="#3A4250">15 cm pour respecter la norme.</text>
        <g transform="translate(14,66)">
          <rect x="0" y="0" width="86" height="16" rx="3" fill="none" stroke="#C87F1E" strokeWidth="1.5" />
          <text x="43" y="11.5" textAnchor="middle" fontFamily="'IBM Plex Mono', monospace" fontSize="8.5" fontWeight="700" letterSpacing="1" fill="#C87F1E">EN REVUE</text>
        </g>
      </g>

      {/* Etiquette version */}
      <g transform="translate(52,52)">
        <rect x="0" y="0" width="60" height="20" rx="3" fill="none" stroke="#3E8C5A" strokeWidth="1.5" />
        <text x="30" y="14" textAnchor="middle" fontFamily="'IBM Plex Mono', monospace" fontSize="10" fontWeight="700" fill="#3E8C5A">v3 → v4</text>
      </g>
    </svg>
  );
}
