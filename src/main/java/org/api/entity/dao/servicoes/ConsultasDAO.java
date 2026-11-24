package org.api.entity.dao.servicoes;

import org.api.entity.Dispositivo;
import org.api.entity.dao.DispositivoDAO;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import static org.api.entity.dao.DispositivoDAO.getDispostivos;

public class ConsultasDAO {

    private final DispositivoDAO dispositivoDAO;

    public ConsultasDAO(DispositivoDAO dispositivoDAO) {
        this.dispositivoDAO = dispositivoDAO;
    }

    public boolean checkDispExists(int idDisp) {
        try {
            return getDispostivos()
                    .stream().filter(d -> d.getIdDispotivo() == idDisp)
                    .findFirst().orElse(null) != null;

        } catch (Throwable e) {
            System.out.println("hnAOFIUHQOEÇ");
            throw new RuntimeException(e);
        }
    }

    public static int LastDip() throws SQLException, IOException {
        System.out.println("jlnfv ");
        List<Dispositivo> dispositivos = null;
        dispositivos = getDispostivos();

        return Math.toIntExact(dispositivos.getFirst().getIdDispotivo());
    }
}
