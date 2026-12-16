package cl.duoc.friocafe.model;

public class CongeladorBebidas extends EquipoArriendo {
    private int capacidadLitros;
    private String tipoPuerta; // "VIDRIO" o "SOLIDA"

    public CongeladorBebidas(String codigo, String marca, String modelo, int diasArriendo,
                             EstadoArriendo estado, Cliente cliente, int capacidadLitros, String tipoPuerta) {
        super(codigo, marca, modelo, diasArriendo, estado, cliente);
        this.capacidadLitros = capacidadLitros;
        this.tipoPuerta = tipoPuerta;
    }

    @Override
    public double calcularCostoArriendo() {
        double tarifaMensual = 25000 + (capacidadLitros * 100.0);
        if ("VIDRIO".equalsIgnoreCase(tipoPuerta)) {
            tarifaMensual += 8000;
        }
        return Math.round(tarifaMensual * (getDiasArriendo() / 30.0));
    }

    @Override
    public String obtenerProtocoloLimpieza() {
        return "Descongelar 4h, sanitizar burletes de puerta " + tipoPuerta + " y limpiar condensador.";
    }

    @Override
    public double calcularCostoMantenimientoPreventivo() {
        return 15000 + (capacidadLitros * 10.0);
    }

    @Override
    public String getTipoNombre() {
        return "Congelador";
    }

    public int getCapacidadLitros() { return capacidadLitros; }
    public void setCapacidadLitros(int capacidadLitros) { this.capacidadLitros = capacidadLitros; }
    public String getTipoPuerta() { return tipoPuerta; }
    public void setTipoPuerta(String tipoPuerta) { this.tipoPuerta = tipoPuerta; }
}