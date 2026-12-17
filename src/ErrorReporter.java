import errors.*;
import lexer.*;

import java.util.List;
import java.util.ArrayList;

public class ErrorReporter {
    public String fileName;
    public String source;
    public String[] sourceLines;
    public boolean errorPresent;
    public List<CompilerError> errors = new ArrayList<>();

    public ErrorReporter(String fileName, String source){
        this.fileName = fileName;
        this.source = source;
        this.sourceLines = this.source.split("\\R", -1);
        errorPresent = false;
    }

    public void report(ErrorPhase phase, int line, int column, String message){
        CompilerError error = new CompilerError(phase, line, column, message);
        errors.add(error);
        errorPresent = true;
    }

    public void report(ErrorPhase phase, int line, int column, String message, String hint){
        CompilerError error = new CompilerError(phase, line, column, message, hint);
        errors.add(error);
        errorPresent = true;
    }

    public void report(ErrorPhase phase, Token token, String message){
        CompilerError error = new CompilerError(phase, token, message);
        errors.add(error);
        errorPresent = true;
    }

    public void report(ErrorPhase phase, Token token, String message, String hint){
        CompilerError error = new CompilerError(phase, token, message, hint);
        errors.add(error);
        errorPresent = true;
    }

    public void printAll(){
        if (errors.size() > 5){
            for (int i = 0; i < 5; i++){
                printError(errors.get(i));
                System.err.println();
            }
            if (errors.size()-5 == 1){
                System.err.println("...And " + (errors.size()-5) + " more error");
            } else {
                System.err.println("...And " + (errors.size()-5) + " more errors");
            }
            
        } else {
            for (CompilerError error : errors){
                printError(error);
                System.err.println();
            }
        }
        
        





        if (!errors.isEmpty()){
            System.exit(1);
        }
    }


    public void printError(CompilerError error){
        if (error.phase == ErrorPhase.LEXER || error.phase == ErrorPhase.PARSER){
            System.err.print("[Syntax Error] ");
        } else if (error.phase == ErrorPhase.TYPE_CHECK){
            System.err.print("[Type Error] ");
        } else if (error.phase == ErrorPhase.IMPORT){
            System.err.print("[Import Error] ");
        }

        System.err.println(error.message);
        System.err.println("  --> " + fileName + ":" + error.line + ":" + error.column);

        
        if (error.line > 9999){
            System.err.println(error.line + " | " + sourceLines[error.line-1]);
        } else if (error.line > 999){
            System.err.println(" " + error.line + " | " + sourceLines[error.line-1]);
        } else if (error.line > 99){
            System.err.println("  " + error.line + " | " + sourceLines[error.line-1]);
        } else if (error.line > 9){
            System.err.println("   " + error.line + " | " + sourceLines[error.line-1]);
        } else {
            System.err.println("    " + error.line + " | " + sourceLines[error.line-1]);
        }
        
        String carotString = "      | ";

        for (int i = 1; i <= error.column; i++){
            if (i == error.column){
                carotString += "^";
            } else {
                carotString += " ";
            }
        }

        System.err.println(carotString);

        if (error.hint != null){
            System.err.println("      hint: " + error.hint);
        }
    }
}
