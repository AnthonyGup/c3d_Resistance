package cunoc.compi2.c3d_resistance.ast;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

public class ErrorSintaxisListener extends BaseErrorListener {

    private final GestorErrores errores;

    public ErrorSintaxisListener(GestorErrores errores) {
        this.errores = errores;
    }

    @Override
    public void syntaxError(Recognizer<?, ?> r, Object sym, int line, int col, String msg, RecognitionException e) {
        errores.agregar(new ErrorCompilacion(TipoError.SINTACTICO, msg, line, col + 1));
    }
}
