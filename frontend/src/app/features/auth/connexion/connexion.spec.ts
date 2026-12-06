import { messageConnexion } from './connexion';

describe('Message d’erreur de connexion', () => {
  it('distingue mauvais identifiants, serveur arrêté et refus du serveur', () => {
    expect(messageConnexion(401)).toContain('incorrect');
    expect(messageConnexion(0)).toContain('ne répond pas');
    expect(messageConnexion(403)).toContain('erreur 403');
  });
});
