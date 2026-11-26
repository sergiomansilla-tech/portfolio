package portfolio.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import portfolio.model.Conocimiento;
import portfolio.model.Experiencia;
import portfolio.model.Proyecto;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ServiceLogicTest {

    @Test
    @DisplayName("La lógica de ordenamiento y filtrado de proyectos debe descartar visible=false y ordenar por orden ascendente")
    void testProyectoFilteringAndSorting() {
        Proyecto p1 = new Proyecto();
        p1.setId("p1");
        p1.setNombre("Proyecto 1");
        p1.setVisible(true);
        p1.setOrden(3L);

        Proyecto p2 = new Proyecto();
        p2.setId("p2");
        p2.setNombre("Proyecto 2 Oculto");
        p2.setVisible(false);
        p2.setOrden(1L);

        Proyecto p3 = new Proyecto();
        p3.setId("p3");
        p3.setNombre("Proyecto 3 Primero");
        p3.setVisible(true);
        p3.setOrden(1L);

        Proyecto p4 = new Proyecto();
        p4.setId("p4");
        p4.setNombre("Proyecto 4 Sin Orden");
        p4.setVisible(true);
        p4.setOrden(null);

        Proyecto clementina = new Proyecto();
        clementina.setId("clementina");
        clementina.setNombre("Clementina");
        clementina.setVisible(true);
        clementina.setOrden(4L);

        Proyecto nutricion = new Proyecto();
        nutricion.setId("encuesta-nutricional");
        nutricion.setNombre("Encuesta Nutricional");
        nutricion.setVisible(true);
        nutricion.setOrden(5L);

        List<Proyecto> list = new ArrayList<>(List.of(p1, p2, p3, p4, clementina, nutricion));

        List<Proyecto> filtered = ProyectoService.filtrarYOrdenar(list);

        assertEquals(3, filtered.size());
        assertEquals("p3", filtered.get(0).getId());
        assertEquals("p1", filtered.get(1).getId());
        assertEquals("p4", filtered.get(2).getId());
    }

    @Test
    @DisplayName("La lógica de ordenamiento de conocimientos debe respetar el orden numérico")
    void testConocimientoSorting() {
        Conocimiento c1 = new Conocimiento();
        c1.setId("c1");
        c1.setOrden(5L);
        c1.setVisible(true);

        Conocimiento c2 = new Conocimiento();
        c2.setId("c2");
        c2.setOrden(1L);
        c2.setVisible(true);

        List<Conocimiento> filtered = List.of(c1, c2).stream()
                .filter(c -> !Boolean.FALSE.equals(c.getVisible()))
                .sorted(Comparator.comparing(Conocimiento::getOrden, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();

        assertEquals("c2", filtered.get(0).getId());
        assertEquals("c1", filtered.get(1).getId());
    }

    @Test
    @DisplayName("ExperienciaService debe excluir ceramica-sp y visible=false, ordenando ascendentemente por orden")
    void testExperienciaFilteringAndSorting() {
        Experiencia legacy = new Experiencia();
        legacy.setId("ceramica-sp");
        legacy.setEmpresa("Cerámica S&P");
        legacy.setVisible(true);
        legacy.setOrden(0L);

        Experiencia oculta = new Experiencia();
        oculta.setId("borrador");
        oculta.setVisible(false);
        oculta.setOrden(1L);

        Experiencia nutricion = new Experiencia();
        nutricion.setId("encuesta-nutricional");
        nutricion.setEmpresa("ISFT N.º 182 — Cátedra de Nutrición");
        nutricion.setVisible(true);
        nutricion.setOrden(2L);

        Experiencia clementina = new Experiencia();
        clementina.setId("clementina");
        clementina.setEmpresa("ISFT N.º 182 — Clementina");
        clementina.setVisible(true);
        clementina.setOrden(1L);

        List<Experiencia> resultado = ExperienciaService.filtrarYOrdenar(
                List.of(legacy, oculta, nutricion, clementina));

        assertEquals(2, resultado.size());
        assertEquals("clementina", resultado.get(0).getId());
        assertEquals("encuesta-nutricional", resultado.get(1).getId());
    }
}
