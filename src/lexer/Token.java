package lexer;
public class Token{
    public final TokenType type;
    public final String lexeme;
    public final Object literal;
    public final int line;
    public final int column;
    
    public Token(String lexeme, TokenType type, Object literal, int line, int column){
        this.lexeme = lexeme;
        this.type = type;
        this.literal = literal;
        this.line = line;
        this.column = column;
    }

    @Override
    public String toString(){
        return "( " + lexeme + " | " + type + " | " + literal + " | " + line + " )";
    }
}