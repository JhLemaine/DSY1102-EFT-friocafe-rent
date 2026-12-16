package cl.duoc.friocafe.persistence;

import cl.duoc.friocafe.model.Cliente;
import cl.duoc.friocafe.model.EquipoArriendo;
import java.sql.SQLException;
import java.util.List;

public interface IEquipoDAO {
    List<EquipoArriendo> listarTodos() throws SQLException;
    List<Cliente> listarClientes() throws SQLException;
    boolean insertar(EquipoArriendo equipo) throws SQLException;
    boolean actualizar(EquipoArriendo equipo) throws SQLException;
    boolean eliminar(String codigo) throws SQLException;
    boolean existeCodigo(String codigo) throws SQLException;
}