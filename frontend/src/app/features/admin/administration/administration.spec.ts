import { profilDe, rolesPourProfil } from './administration';

describe('Profils des comptes utilisateurs', () => {
  it('déduit le profil des rôles', () => {
    expect(profilDe(['ROLE_USER', 'ROLE_GESTIONNAIRE', 'ROLE_ADMIN'])).toBe('ADMIN');
    expect(profilDe(['ROLE_USER', 'ROLE_GESTIONNAIRE'])).toBe('GESTIONNAIRE');
    expect(profilDe(['ROLE_USER'])).toBe('AUCUN');
  });

  it('change les rôles en gardant ROLE_USER', () => {
    expect(rolesPourProfil(['ROLE_USER', 'ROLE_GESTIONNAIRE'], 'ADMIN')).toEqual([
      'ROLE_USER',
      'ROLE_GESTIONNAIRE',
      'ROLE_ADMIN',
    ]);
    expect(
      rolesPourProfil(['ROLE_USER', 'ROLE_GESTIONNAIRE', 'ROLE_ADMIN'], 'GESTIONNAIRE'),
    ).toEqual(['ROLE_USER', 'ROLE_GESTIONNAIRE']);
    expect(rolesPourProfil(['ROLE_USER', 'ROLE_GESTIONNAIRE'], 'AUCUN')).toEqual(['ROLE_USER']);
  });
});
