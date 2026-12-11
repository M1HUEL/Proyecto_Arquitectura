package broker;

import comun.tema.Tema;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class GestorSuscriptores {

  private final Map<Tema, List<Suscriptor>> suscriptores = new ConcurrentHashMap<>();

  public void agregarSuscriptor(Suscriptor suscriptor) {
    if (suscriptor == null) {
      throw new IllegalArgumentException("El suscriptor no puede ser nulo");
    }
    List<Suscriptor> lista = this.suscriptores
      .computeIfAbsent(suscriptor.obtenerTema(), tema -> new CopyOnWriteArrayList<>());
    lista.removeIf(actual -> actual.obtenerId().equals(suscriptor.obtenerId()));
    lista.add(suscriptor);
  }

  public void eliminarSuscriptor(String id) {
    for (Map.Entry<Tema, List<Suscriptor>> entrada : this.suscriptores.entrySet()) {
      List<Suscriptor> lista = entrada.getValue();
      lista.removeIf(suscriptor -> suscriptor.obtenerId().equals(id));
      if (lista.isEmpty()) {
        this.suscriptores.remove(entrada.getKey(), lista);
      }
    }
  }

  public Collection<Suscriptor> obtenerSuscriptores() {
    return this.suscriptores.values().stream()
      .flatMap(List::stream)
      .toList();
  }

  public Collection<Suscriptor> obtenerSuscriptoresPorTema(Tema tema) {
    if (tema == null) {
      return List.of();
    }
    List<Suscriptor> lista = this.suscriptores.get(tema);
    return lista == null ? List.of() : List.copyOf(lista);
  }

  public int contarSuscriptoresPorTema(Tema tema) {
    if (tema == null) {
      return 0;
    }
    List<Suscriptor> lista = this.suscriptores.get(tema);
    return lista == null ? 0 : lista.size();
  }

  public void limpiarSuscriptores() {
    this.suscriptores.clear();
  }
}
