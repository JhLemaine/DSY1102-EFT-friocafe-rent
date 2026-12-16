package cl.duoc.friocafe.model;

public abstract class EquipoArriendo implements Mantenible {
    private String codigo;
    private String marca;
    private String modelo;
    private int diasArriendo;
    private EstadoArriendo estado;
    private Cliente cliente;

    protected EquipoArriendo(String codigo, String marca, String modelo, int diasArriendo, EstadoArriendo estado, Cliente cliente) {
        this.codigo = codigo;
        this.marca = marca;
        this.modelo = modelo;
        this.diasArriendo = diasArriendo;
        this.estado = estado;
        this.cliente = cliente;
    }

    // Método polimórfico principal (C2)
    public abstract double calcularCostoArriendo();

    // Sobrecarga de método (IE 1.2.1): aplica descuento porcentual
    public double calcularCostoArriendo(double porcentajeDescuento) {
        double base = calcularCostoArriendo();
        return base - (base * (porcentajeDescuento / 100.0));
    }

    public abstract String getTipoNombre();

    // Getters y Setters
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public int getDiasArriendo() { return diasArriendo; }
    public void setDiasArriendo(int diasArriendo) { this.diasArriendo = diasArriendo; }
    public EstadoArriendo getEstado() { return estado; }
    public void setEstado(EstadoArriendo estado) { this.estado = estado; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
}