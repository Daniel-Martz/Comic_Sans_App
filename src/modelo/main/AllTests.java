package modelo.main;

import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

@Suite
@SuiteDisplayName("Suite Completa de Pruebas del Sistema")
@SelectPackages({
    "modelo.aplicacion.test", 
    "modelo.producto.test", 
    "modelo.usuario.test",
    "modelo.filtro.test",
    "modelo.notificacion.test",
    "modelo.descuento.test",
    "modelo.solicitud.test"
    
})
/*
 * Ejecuta todos los tests
 */
public class AllTests {

}