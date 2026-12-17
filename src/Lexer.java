import java.util.ArrayList;
import java.util.List;
import lexer.Token;
import lexer.TokenType;
import errors.*;


public class Lexer{
    private final String source;
    private final List<Token> tokens = new ArrayList<>();
    public ErrorReporter reporter;
    
    private int start = 0;   // Points to the first character in the token being scanned
    private int current = 0; // Points to the character currently being looked at
    private int line = 1;
    private int column = 1;
    private int startCol = 1;
    
    public Lexer(String source, ErrorReporter reporter){
        this.source = source;
        this.reporter = reporter;
    }
    
    // method returing the list of tokens, iterates through every character, called from the instantiated Lexer object
    public List<Token> scanTokens(){
        while (current < source.length()){
            start = current;
            scanToken();
        }
        
        tokens.add(new Token("", TokenType.EOF, null, line, column));
        return tokens;
    }
    

    // primary logic method that reads the current character and reacts accordingly, adding simple tokens or referring to handler methods
    private void scanToken() {
        startCol = column;
        char c = advance();

        switch (c) {
            // Simple Single Characters
            case '(' -> addToken(TokenType.LEFT_PAREN);
            case ')' -> addToken(TokenType.RIGHT_PAREN);
            case '{' -> addToken(TokenType.LEFT_BRACE);
            case '}' -> addToken(TokenType.RIGHT_BRACE);
            case '[' -> addToken(TokenType.LEFT_BRACK);
            case ']' -> addToken(TokenType.RIGHT_BRACK);
            case ',' -> addToken(TokenType.COMMA);
            case '+' -> operatorHandler();
            case '-' -> operatorHandler();
            case '*' -> operatorHandler();
            case ';' -> addToken(TokenType.SEMICOLON);
            case '%' -> operatorHandler();
            case '^' -> operatorHandler();
            case '@' -> operatorHandler();
            case '/' -> {
                if (peek() == '/') {
                    advance(); 
                    while (peek() != '\n' && peek() != '\0') {
                        advance();
                    }
                } else {
                    operatorHandler();
                }
            }
            case '.' -> {
                if (peek() == '.' && peekNext() == '.'){
                    advance();
                    advance();
                    tokens.add(new Token(source.substring(start, current), TokenType.ELLIPSES, null, line, column));
                } else {
                    addToken(TokenType.DOT);
                }
            }

            case '|' -> {
                if (peek() == '|'){
                    advance();
                    tokens.add(new Token("||", TokenType.OR, null, line, column-2));
                } else {
                    reporter.report(ErrorPhase.LEXER, line, startCol, "Unexpected character '|'", "Did you mean '||'?");
                }
            }
            case '&' ->{
                if (peek() == '&'){
                    advance();
                    tokens.add(new Token("&&", TokenType.AND, null, line, column-2));
                } else {
                    reporter.report(ErrorPhase.LEXER, line, startCol, "Unexpected character '&'", "Did you mean '&&'?");
                }
            } 
            
            // special characters
            case '<' -> comparisonHandler();
            case '>' -> comparisonHandler();
            case '=' -> comparisonHandler();
            case '!' -> comparisonHandler();
            case '"' -> stringHandler();
                                
            // skip spaces, tabs, increment line upon newline 
            case ' ', '\r', '\t' -> { }
            case '\n' -> { tokens.add(new Token("\n", TokenType.NEWLINE, '\n', line, column)); line++; column = 1;}
    
            // referring to identifier and number handlers, or returning error if character is completely unrecognized
            default -> {if (isAlpha(c)){identifierHandler();} 
                        else if (isNumber(c)){numberHandler();}
                        else {reporter.report(ErrorPhase.LEXER, line, startCol, "Unrecognized character '" + c + "'");}}
        }
    }
    

    // specific handler methods for strings, identifiers and keyword identification, numerical values, and multiple-character comparisons like == or !=
    private void stringHandler(){

        if (current + 1 >= source.length()){
            reporter.report(ErrorPhase.LEXER, line, startCol, "Unterminated string literal");
            return;
        }
        char c = advance();
        while (c != '"'){
            if (current + 1 <= source.length()){
                c = advance();
            } else {
                reporter.report(ErrorPhase.LEXER, line, startCol, "Unterminated string literal");
                return;
            }
        }
        tokens.add(new Token(source.substring(start, current), TokenType.STRING, source.substring(start + 1, current-1), line, startCol));
    }

    private void identifierHandler(){
        String temp;
        while (isAlpha(peek()) || isNumber(peek())){
            advance();
        }
        temp = source.substring(start, current);
        
        switch (temp){
            case "if" -> tokens.add(new Token(temp, TokenType.IF, null, line, startCol));
            case "else" -> tokens.add(new Token(temp, TokenType.ELSE, null, line, startCol));
            case "for" -> tokens.add(new Token(temp, TokenType.FOR, null, line, startCol));
            case "while" -> tokens.add(new Token(temp, TokenType.WHILE, null, line, startCol));
            case "return" -> tokens.add(new Token(temp, TokenType.RETURN, null, line, startCol));
            case "fun" -> tokens.add(new Token(temp, TokenType.FUNCTION, null, line, startCol));
            case "class" -> tokens.add(new Token(temp, TokenType.CLASS, null, line, startCol));
            case "let" -> tokens.add(new Token(temp, TokenType.LET, null, line, startCol));
            case "none" -> tokens.add(new Token(temp, TokenType.NULL, null, line, startCol));
            case "in" -> tokens.add(new Token(temp, TokenType.IN, null, line, startCol));
            case "where" -> tokens.add(new Token(temp, TokenType.WHERE, null, line, startCol));
            case "import" -> tokens.add(new Token(temp, TokenType.IMPORT, null, line, startCol));
            case "break" -> tokens.add(new Token(temp, TokenType.BREAK, null, line, startCol));
            case "continue" -> tokens.add(new Token(temp, TokenType.CONTINUE, null, line, startCol));
            // boolean literals
            case "true" -> tokens.add(new Token(temp, TokenType.BOOLEAN, true, line, startCol));
            case "false" -> tokens.add(new Token(temp, TokenType.BOOLEAN, false, line, startCol));
            // identifier
            default -> tokens.add(new Token(temp, TokenType.IDENTIFIER, null, line, startCol));
        }
        


    }
    
    private void comparisonHandler(){
        if (current <= source.length()-1 && source.charAt(current) == '='){
            advance();
            column -= 2;
            switch (source.charAt(current-2)){
                case '=' -> tokens.add(new Token(source.substring(start, current), TokenType.EQUAL_EQUAL, null, line, startCol));
                case '>' -> tokens.add(new Token(source.substring(start, current), TokenType.GREATER_EQUAL, null, line, startCol));
                case '<' -> tokens.add(new Token(source.substring(start, current), TokenType.LESS_EQUAL, null, line, startCol));
                case '!' -> tokens.add(new Token(source.substring(start, current), TokenType.NOT_EQUAL, null, line, startCol));
            }
            column += 2;
        } else {
            char c = source.charAt(current-1);
            column -= 1;
            switch (c){
                case '=' -> addToken(TokenType.EQUAL);
                case '>' -> addToken(TokenType.GREATER);
                case '<' -> addToken(TokenType.LESS);
                case '!' -> addToken(TokenType.NOT);
            }
            column += 1;
        }
        
    }

    private void operatorHandler(){
        if (current <= source.length()-1 && source.charAt(current) == '='){
            advance();
            column -= 2;
            switch (source.charAt(current-2)){
                case '+' -> tokens.add(new Token(source.substring(start, current), TokenType.PLUS_EQUAL, null, line, startCol));
                case '-' -> tokens.add(new Token(source.substring(start, current), TokenType.MINUS_EQUAL, null, line, startCol));
                case '*' -> tokens.add(new Token(source.substring(start, current), TokenType.STAR_EQUAL, null, line, startCol));
                case '/' -> tokens.add(new Token(source.substring(start, current), TokenType.SLASH_EQUAL, null, line, startCol));
                case '%' -> tokens.add(new Token(source.substring(start, current), TokenType.MOD_EQUAL, null, line, startCol));
                case '^' -> tokens.add(new Token(source.substring(start, current), TokenType.EXPONENT_EQUAL, null, line, startCol));
                case '@' -> tokens.add(new Token(source.substring(start, current), TokenType.AT_EQUAL, null, line, startCol));
            }
            column += 2;
        } else {
            char c = source.charAt(current-1);
            column -= 1;
            switch (c){
                case '+' -> addToken(TokenType.PLUS);
                case '-' -> addToken(TokenType.MINUS);
                case '*' -> addToken(TokenType.STAR);
                case '/' -> addToken(TokenType.SLASH);
                case '%' -> addToken(TokenType.MOD);
                case '^' -> addToken(TokenType.EXPONENT);
                case '@' -> addToken(TokenType.AT);
            }
            column += 1;
        }
        
    }
    
    private void numberHandler(){
        String temp;
        
        while (isNumber(peek())){
            advance();
        }

        if (peek() == '.' && peekNext() != '.'){
            advance();
            while (isNumber(peek())){
                advance();
            }
            temp = source.substring(start, current);
            tokens.add(new Token(temp, TokenType.NUMBER, Double.parseDouble(temp), line, startCol));
            return;
        }
        temp = source.substring(start, current);
        
        tokens.add(new Token(temp, TokenType.NUMBER, Integer.parseInt(temp), line, startCol));
        
    }


    // specific helper methods for checking the 'type' of a character (i.e. alphabetical or numerical)
    private boolean isAlpha(char c) {
        return switch (c) {
            case 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm',
                 'n', 'o', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z',
                 'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M',
                 'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z',
                 '_' -> true;
            default -> false;
        };
    }
    
    private boolean isNumber(char c) {
        return switch (c) {
            case '0', '1', '2', '3', '4', '5', '6', '7', '8', '9' -> true;
            default -> false;
        };
    }


    // quick function for adding simple tokens without literal values
    private void addToken(TokenType type) {
        addToken(type, null);
    }
    
    private void addToken(TokenType type, Object literal) {
        String text = source.substring(start, current);
        tokens.add(new Token(text, type, literal, line, column));
    }
    

    // navigational helper methods for iterating through the text file
    private char advance() {
        column++;
        return source.charAt(current++);

    }

    private char peek(){
        if (current >= source.length()){
            return '\0';
        } else {
            return source.charAt(current);
        }
    }

    private char peekNext(){
        if (current+1 >= source.length()){
            return '\0';
        } else {
            return source.charAt(current+1);
        }
    }
    
    
}