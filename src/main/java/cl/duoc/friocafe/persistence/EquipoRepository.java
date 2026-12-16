package cl.duoc.friocafe.persistence;

import cl.duoc.friocafe.exception.ValidacionNegocioException;
import cl.duoc.friocafe.model.Cliente;
import cl.duoc.friocafe.model.EquipoArriendo;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EquipoRepository {
    private final IEquipoDAO equipoDAO;
    private final List<EquipoArriendo> cacheEquipos;

    public EquipoRepository(IEquipoDAO equipoDAO) {
        this.equipoDAO = equipoDAO;
        this.cacheEquipos = new ArrayList<>();
    }

    public List<EquipoArriendo> obtenerTodos() throws SQLException {
        cacheEquipos.clear();
        cacheEquipos.addAll(equipoDAO.listarTodos());
        return new ArrayList<>(cacheEquipos);
    }

    public List<Cliente> obtenerClientes() throws SQLException {
        return equipoDAO.listarClientes();
    }

    public void registrar(EquipoArriendo equipo) throws SQLException, ValidacionNegocioException {
        if (equipoDAO.existeCodigo(equipo.getCodigo())) {
            throw new ValidacionNegocioException("El código " + equipo.getCodigo() + " ya existe en el sistema.");
        }
        if (equipoDAO.insertar(equipo)) {
            cacheEquipos.add(equipo);
        }
    }

    public void actualizar(EquipoArriendo equipo) throws SQLException, ValidacionNegocioException {
        if (!equipoDAO.actualizar(equipo)) {
            throw new ValidacionNegocioException("No se pudo actualizar el equipo " + equipo.getCodigo());
        }
        for (int i = 0; i < cacheEquipos.size(); i++) {
            if (cacheEquipos.get(i).getCodigo().equals(equipo.getCodigo())) {
                cacheEquipos.set(i, equipo);
                break;
            }
        }
    }

    public void eliminar(String codigo) throws SQLException, ValidacionNegocioException {
        if (!equipoDAO.eliminar(codigo)) {
            throw new ValidacionNegocioException("No se encontró el equipo a eliminar.");
        }
        cacheEquipos.removeIf(e -> e.getCodigo().equals(codigo));
    }

    public double calcularTotalArriendos() {
        double suma = 0;
        for (EquipoArriendo eq : cacheEquipos) {
            suma += eq.calcularCostoArriendo();
        }
        return suma;
    }
}