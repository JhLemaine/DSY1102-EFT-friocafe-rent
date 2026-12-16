package cl.duoc.friocafe.model;

public class MaquinaCafe extends EquipoArriendo {
    private int cantidadBoquillas;
    private boolean tieneMolinilloIntegrado;

    public MaquinaCafe(String codigo, String marca, String modelo, int diasArriendo,
                       EstadoArriendo estado, Cliente cliente, int cantidadBoquillas, boolean tieneMolinilloIntegrado) {
        super(codigo, marca, modelo, diasArriendo, estado, cliente);
        this.cantidadBoquillas = cantidadBoquillas;
        this.tieneMolinilloIntegrado = tieneMolinilloIntegrado;
    }

    @Override
    public double calcularCostoArriendo() {
        double tarifaMensual = 35000 + (cantidadBoquillas * 12000.0);
        if (tieneMolinilloIntegrado) {
            tarifaMensual += 10000;
        }
        return Math.round(tarifaMensual * (getDiasArriendo() / 30.0));
    }

    @Override
    public String obtenerProtocoloLimpieza() {
        return "Descalcificación de caldera, purga de " + cantidadBoquillas + " boquillas" +
                (tieneMolinilloIntegrado ? " y calibración de muelas de molinillo." : ".");
    }

    @Override
    public double calcularCostoMantenimientoPreventivo() {
        return 22000 + (cantidadBoquillas * 4000.0);
    }

    @Override
    public String getTipoNombre() {
        return "Cafetera";
    }

    public int getCantidadBoquillas() { return cantidadBoquillas; }
    public void setCantidadBoquillas(int cantidadBoquillas) { this.cantidadBoquillas = cantidadBoquillas; }
    public boolean isTieneMolinilloIntegrado() { return tieneMolinilloIntegrado; }
    public void setTieneMolinilloIntegrado(boolean tieneMolinilloIntegrado) { this.tieneMolinilloIntegrado = tieneMolinilloIntegrado; }
}