package errors;
import lexer.*;

public class CompilerError {
    public ErrorPhase phase;
    public int line;
    public int column;
    public String message;
    public String hint;

    public CompilerError(ErrorPhase phase, int line, int column, String message){
        this.phase = phase;
        this.line = line;
        this.column = column;
        this.message = message;
        this.hint = null;
    }

    public CompilerError(ErrorPhase phase, int line, int column, String message, String hint){
        this.phase = phase;
        this.line = line;
        this.column = column;
        this.message = message;
        this.hint = hint;
    }

    public CompilerError(ErrorPhase phase, Token token, String message){
        this.phase = phase;
        this.line = token.line;
        this.column = token.column;
        this.message = message;
        this.hint = null;
    }

    public CompilerError(ErrorPhase phase, Token token, String message, String hint){
        this.phase = phase;
        this.line = token.line;
        this.column = token.column;
        this.message = message;
        this.hint = hint;
    }
}
