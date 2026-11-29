package comun.tema;

public enum Tema {
  DOMINIO_INICIAR_PARTIDA("dominio.iniciar_partida"),
  DOMINIO_CANTAR_CARTA("dominio.cantar_carta"),
  JUEGO_VALIDAR_CASILLA("juego.validar_casilla"),
  JUEGO_VALIDAR_PATRON("juego.validar_patron"),
  JUEGO_VALIDAR_VICTORIA("juego.validar_victoria"),
  DOMINIO_FIN_CARTAS("dominio.fin_cartas"),
  DOMINIO_CASILLA_VALIDADA("dominio.casilla_validada"),
  DOMINIO_CASILLA_INVALIDADA("dominio.casilla_invalidada"),
  DOMINIO_PATRON_VALIDADO("dominio.patron_validado"),
  DOMINIO_PATRON_INVALIDADO("dominio.patron_invalidado"),
  DOMINIO_PATRON_DUPLICADO("dominio.patron_duplicado"),
  DOMINIO_VICTORIA_VALIDADA("dominio.victoria_validada"),
  DOMINIO_VICTORIA_INVALIDADA("dominio.victoria_invalidada"),
  DOMINIO_PARTIDA_TERMINADA("dominio.partida_terminada"),
  DOMINIO_PARTIDA_TERMINADA_FIN_CARTAS("dominio.partida_terminada_fin_cartas");

  private final String nombre;

  Tema(String nombre) {
    this.nombre = nombre;
  }

  public String getNombre() {
    return this.nombre;
  }

  @Override
  public String toString() {
    return this.nombre;
  }
}
