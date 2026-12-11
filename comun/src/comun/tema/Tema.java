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
  DOMINIO_PARTIDA_TERMINADA_FIN_CARTAS("dominio.partida_terminada_fin_cartas"),
  JUEGO_SELECCIONAR_TABLERO("juego.seleccionar_tablero"),
  JUEGO_CONFIRMAR_LISTO("juego.confirmar_listo"),
  JUEGO_SALIR_PARTIDA("juego.salir_partida"),
  DOMINIO_TABLEROS_DISPONIBLES("dominio.tableros_disponibles"),
  DOMINIO_TABLERO_ASIGNADO("dominio.tablero_asignado"),
  DOMINIO_TABLERO_INVALIDO("dominio.tablero_invalido"),
  DOMINIO_ESTADO_JUGADOR("dominio.estado_jugador"),
  DOMINIO_JUGADOR_SALIO("dominio.jugador_salio"),
  DOMINIO_PARTIDA_CANCELADA("dominio.partida_cancelada"),
  DOMINIO_PARTIDA_LISTA("dominio.partida_lista"),
  BROKER_SUSCRIBIR("broker.suscribir"),
  BROKER_DESUSCRIBIR("broker.desuscribir");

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
