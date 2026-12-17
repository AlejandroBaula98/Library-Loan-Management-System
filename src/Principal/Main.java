
package Principal;

import Controlador.CtrlEstudiante;
import Vista.LogIn;
import Modelo.UsuarioService;
import Controlador.CtrlLogin;
import Modelo.ConsultaPrestamo;
import Modelo.Usuario;
import Vista.frmPrestamoE;

public class Main {

    public static void main(String[] args) {
     LogIn vista = new LogIn();
    UsuarioService service = new UsuarioService();
    CtrlLogin ctrl = new CtrlLogin(vista, service);
    
    ctrl.iniciar();
}
    }  




