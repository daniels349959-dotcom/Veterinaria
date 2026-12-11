package veterinaria.service;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import veterinaria.model.Mascota;


public class HibernateService {
    private final SessionFactory fabrica;

    public HibernateService(SessionFactory fabrica) {
        this.fabrica = fabrica;
    }

    public int guardarMascotaConVisitas(Mascota mascota) {
        try (Session sesion = fabrica.openSession()) {
            Transaction transaccion = sesion.beginTransaction();
            try {
                sesion.persist(mascota);
                transaccion.commit();
                return mascota.getId();
            } catch (RuntimeException fallo) {
                revertir(transaccion, fallo);
                throw fallo;
            }
        }
    }

    public Mascota buscarFichaCompleta(int mascotaId) {
        String hql = """
                SELECT m FROM Mascota m
                LEFT JOIN FETCH m.visitas
                WHERE m.id = :id
                """;
        try (Session sesion = fabrica.openSession()) {
            return sesion.createSelectionQuery(hql, Mascota.class)
                    .setParameter("id", mascotaId)
                    .uniqueResult();
        }
    }

    private void revertir(Transaction transaccion, RuntimeException fallo) {
        if (transaccion.isActive()) {
            try {
                transaccion.rollback();
            } catch (RuntimeException falloRollback) {
                fallo.addSuppressed(falloRollback);
            }
        }
    }
}
