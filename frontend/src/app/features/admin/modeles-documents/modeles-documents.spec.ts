import { verifierFichierModele } from './modeles-documents';

describe('Vérification du fichier d’un modèle', () => {
  it('accepte un PDF ou un document Word de moins de 10 Mo', () => {
    expect(verifierFichierModele({ type: 'application/pdf', size: 200_000 })).toBeNull();
    expect(
      verifierFichierModele({
        type: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
        size: 5 * 1024 * 1024,
      }),
    ).toBeNull();
  });

  it('refuse une image et un fichier de plus de 10 Mo', () => {
    expect(verifierFichierModele({ type: 'image/png', size: 1000 })).toContain('Format');
    expect(verifierFichierModele({ type: 'application/pdf', size: 11 * 1024 * 1024 })).toContain(
      '10 Mo',
    );
  });
});
