package veterinaria.service;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import veterinaria.model.Mascota;
import veterinaria.model.Visita;

import java.math.BigDecimal;
import java.util.List;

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

    public void moverVisita(int visitaId, int mascotaDestinoId) {
        fabrica.inTransaction(sesion -> {
            Visita visita = sesion.find(Visita.class, visitaId);
            if (visita == null) {
                throw new IllegalArgumentException("No existe la visita con id " + visitaId + ".");
            }
            Mascota destino = sesion.find(Mascota.class, mascotaDestinoId);
            if (destino == null) {
                throw new IllegalArgumentException("No existe la mascota con id " + mascotaDestinoId + ".");
            }
            destino.addVisita(visita);
        });
    }

    public List<Visita> visitasCaras(BigDecimal importeMinimo) {
        String hql = """
                SELECT v FROM Visita v
                JOIN FETCH v.mascota
                WHERE v.importe > :minimo
                ORDER BY v.importe DESC, v.id
                """;
        try (Session sesion = fabrica.openSession()) {
            return sesion.createSelectionQuery(hql, Visita.class)
                    .setParameter("minimo", importeMinimo)
                    .getResultList();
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
