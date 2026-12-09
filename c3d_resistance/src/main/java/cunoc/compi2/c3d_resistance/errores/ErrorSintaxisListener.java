package cunoc.compi2.c3d_resistance.errores;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

public class ErrorSintaxisListener extends BaseErrorListener {

    private final GestorErrores gestorErrores;

    public ErrorSintaxisListener(GestorErrores gestorErrores) {
        this.gestorErrores = gestorErrores;
    }

    @Override
    public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol, int line, int charPositionInLine, String msg, RecognitionException e) {
        ErrorCompilacion error = new ErrorCompilacion(TipoError.SINTACTICO, msg, line, charPositionInLine + 1);
        gestorErrores.agregar(error);
    }

}
