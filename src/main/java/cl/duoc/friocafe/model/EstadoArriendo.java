package cl.duoc.friocafe.model;

public enum EstadoArriendo {
    DISPONIBLE("Disponible"),
    ARRENDADO("Arrendado"),
    EN_MANTENCION("En Mantención"),
    DEVUELTO("Devuelto");

    private final String etiqueta;

    EstadoArriendo(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public EstadoArriendo siguiente() {
        EstadoArriendo[] valores = values();
        int siguienteIdx = this.ordinal() + 1;
        return (siguienteIdx < valores.length) ? valores[siguienteIdx] : null;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}