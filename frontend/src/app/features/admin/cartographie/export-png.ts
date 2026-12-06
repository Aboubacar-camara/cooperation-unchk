import {
  VilleCarte,
  courbeDepuisDakar,
  estDakar,
  HAUTEUR,
  LARGEUR,
  versPixels,
} from '../../../shared/world-map/world-map';
import { COULEURS_REGION } from '../../public/couleurs-region';

/**
 * « Exporter la carte (PNG) » : redessine la carte dans un <canvas> (fond en points,
 * lignes depuis Dakar, points des villes) puis le télécharge en image PNG.
 */
export async function exporterCartePng(
  villes: VilleCarte[],
  selection: string | null,
): Promise<void> {
  const canvas = document.createElement('canvas');
  canvas.width = LARGEUR;
  canvas.height = HAUTEUR;
  const ctx = canvas.getContext('2d')!;

  // 1. Fond marine foncé puis image du monde en points
  ctx.fillStyle = '#18323f';
  ctx.fillRect(0, 0, LARGEUR, HAUTEUR);
  const fond = new Image();
  fond.src = 'assets/monde-points.svg';
  await fond.decode();
  ctx.drawImage(fond, 0, 0, LARGEUR, HAUTEUR);

  // 2. Lignes Dakar → ville
  ctx.lineCap = 'round';
  for (const v of villes.filter((ville) => !estDakar(ville))) {
    ctx.strokeStyle = v.region === 'AFRIQUE' ? '#E08121' : '#4FA3E0';
    ctx.lineWidth = v.cle === selection ? 9 : 5;
    ctx.globalAlpha = v.cle === selection ? 1 : 0.55;
    ctx.stroke(new Path2D(courbeDepuisDakar(v.latitude, v.longitude)));
  }
  ctx.globalAlpha = 1;

  // 3. Points des villes (bordés de blanc). Les points font environ 14 px sur une carte d'environ 900 px de large,
  //    on les agrandit donc dans les mêmes proportions pour l'image de 3600 px.
  for (const v of villes) {
    const p = versPixels(v.latitude, v.longitude);
    const rayon = v.cle === selection || estDakar(v) ? 36 : 28;
    ctx.beginPath();
    ctx.arc(p.x, p.y, rayon, 0, 2 * Math.PI);
    ctx.fillStyle = COULEURS_REGION[v.region].carte;
    ctx.fill();
    ctx.lineWidth = 10;
    ctx.strokeStyle = '#ffffff';
    ctx.stroke();
  }

  // 4. Téléchargement
  const lien = document.createElement('a');
  lien.href = canvas.toDataURL('image/png');
  lien.download = `cartographie-partenariats-${new Date().toISOString().substring(0, 10)}.png`;
  lien.click();
}
