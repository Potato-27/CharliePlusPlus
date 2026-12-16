import lexer.*;
import nodes.*;
import errors.*;
import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class Parser {
    public List<Token> tokens;
    private int current = 0;


    public ErrorReporter reporter;

    // I didn't actually know you could define classes like this but this is a good way of doing this
    private static class ParseError extends RuntimeException {}


    // names of built-in functions
    private Set<String> funNames = new HashSet<>(Set.of("print", "inputString", "inputNum", "ln", "log", 
        "sin", "cos", "tan", "arcsin", "arccos", "arctan", "int", "floor", "copy", "append", "concat", "shape", "dim", "sqrt", "abs"
    ));

    
    
    public Parser(List<Token> tokens, ErrorReporter reporter){
        this.tokens = tokens;
        this.reporter = reporter;
    }

    // primary method called on the instantiated object, returning the list of nodes in which the file has been parsed to, iterates through the tokens from the lexer
    public List<Stmt> parse(){
        for (int i = 0; i < tokens.size(); i++){
            if (tokens.get(i).type == TokenType.FUNCTION && i + 1 < tokens.size()){
                funNames.add(tokens.get(i+1).lexeme);
            }
        }
        List<Token> newTokens = new ArrayList<>();

        // implicit multiplication loop (if tokens "2" and "x" next to one another, inserts topken "*" between so 2x -> 2 * x)
        for (int i = 0; i < tokens.size(); i++){
            newTokens.add(tokens.get(i));
            if (i + 1 < tokens.size()){
                if (tokens.get(i).type == TokenType.NUMBER && tokens.get(i+1).type == TokenType.LEFT_PAREN){
                    newTokens.add(new Token("*", TokenType.STAR, null, tokens.get(i).line, tokens.get(i).column));
                }
                //if (tokens.get(i).type == TokenType.IDENTIFIER && tokens.get(i+1).type == TokenType.LEFT_PAREN && !funNames.contains(tokens.get(i).lexeme)){
                //    newTokens.add(new Token("*", TokenType.STAR, null, tokens.get(i).line));
                //}
                if (tokens.get(i).type == TokenType.RIGHT_PAREN && (tokens.get(i+1).type == TokenType.NUMBER || tokens.get(i+1).type == TokenType.IDENTIFIER || tokens.get(i+1).type == TokenType.LEFT_PAREN)){
                    newTokens.add(new Token("*", TokenType.STAR, null, tokens.get(i).line, tokens.get(i).column));
                }
                if (tokens.get(i).type == TokenType.NUMBER && tokens.get(i+1).type == TokenType.IDENTIFIER){
                    newTokens.add(new Token("*", TokenType.STAR, null, tokens.get(i).line, tokens.get(i).column));
                }
            }
            
        }
        tokens = newTokens;


        
        List<Stmt> statements = new ArrayList<>();

        while (peek().type != TokenType.EOF){
            if (match(TokenType.NEWLINE)){
                continue;
            } else {
                try {
                    statements.add(declaration());
                } catch (ParseError e){
                    synchronize();
                }
                
            }
        }

        return statements;
    }

    // main directing method, diverts to appropriate method depending on the leading keyword of a statement, if not a declaration statement then calling and returning statement()
    public Stmt declaration(){
        if (match(TokenType.LET)){
            return varDeclaration();
        } else if (match(TokenType.FUNCTION)){
            return funDeclaration();
        } else if (match(TokenType.IMPORT)){
            if (match(TokenType.IDENTIFIER)){
                return new ImportNode(previous());
            } else {
                throw error(previous(), "Expected identifier after keyword 'import'");
            }
        } else {
            return statement();
        }
    }

    // handles logic for the declaration of variables and returns a VarDeclNode
    public Stmt varDeclaration(){
        Token name = null;
        Expr initializer = null;
        
        if (check(TokenType.IDENTIFIER)){
            name = advance();
        } else {
            throw error(previous(), "Expected identifier after keyword 'let'");
        }

        if (match(TokenType.EQUAL)){
            initializer = expression();
        } else if (match(TokenType.NEWLINE, TokenType.EOF)){
            return new VarDeclNode(name);
        } else {
            if (peek().type == TokenType.IDENTIFIER || peek().type == TokenType.STRING || peek().type == TokenType.NUMBER || peek().type == TokenType.TRUE || peek().type == TokenType.FALSE || peek().type == TokenType.LEFT_PAREN){
                throw error(peek(), "Expected token '=' before initializer for variable declaration");
            }
            throw error(peek(), "Expected newline or assignment after variable declaration");
        }

        if (match(TokenType.NEWLINE, TokenType.EOF)){
            return new VarDeclNode(name, initializer);
        } else {
            throw error(peek(), "Expected newline after variable declaration");
        }
    }

    // handles logic for the declaration of functions and calls Block() to get the list of statements within the block for said function and returns a FunDeclNode
    public Stmt funDeclaration(){
        Token name = null;
        List<Token> parameters = new ArrayList<>();
        BlockNode block = null;
        
        if (check(TokenType.IDENTIFIER)){
            name = advance();
        } else {
            throw error(previous(), "Expected identifier after keyword 'fun'");
        }

        if (check(TokenType.LEFT_PAREN)){
            advance();
        } else {
            throw error(previous(), "Expected token '(' after function name");
        }

        if (check(TokenType.RIGHT_PAREN)){
            advance();
        } else if (match(TokenType.IDENTIFIER)){
            parameters.add(previous());
            while (match(TokenType.COMMA)){
                if (match(TokenType.IDENTIFIER)){
                    parameters.add(previous());
                } else {
                    throw error(previous(), "Expected identifier in parameters for function declaration");
                }
            }
            if (!match(TokenType.RIGHT_PAREN)){
                if (check(TokenType.IDENTIFIER)){
                    throw error(previous(), "Expected token ','");
                }
                throw error(previous(), "Expected token ')'");
            }
        } else {
            throw error(previous(), "Expected token ')'");
        }

        if (match(TokenType.LEFT_BRACE)){
            block = block();
        } else if (match(TokenType.EQUAL)){
            List<Stmt> statements = new ArrayList<>();
            if (match(TokenType.IF)){
                statements.add(piecewise());
            } else {
                statements.add(new ReturnNode(expression()));
            }
            
            block = new BlockNode(statements);
        } else {
            throw error(peek(), "Expected tokens '{' or '=' for function declaration");
        }

        return new FunDeclNode(name, block, parameters);
    }

    // parses piecewise single-line functions declarations 
    public Stmt piecewise(){

        Stmt ifBlock = null;
        Stmt elseBlock = null;

        Expr condition = expression();
        toNext();

        consume(TokenType.LEFT_BRACE, "Expected block after condition in piecewise declaration");

        List<Stmt> stmts = new ArrayList<>();
        toNext();
        stmts.add(new ReturnNode(expression()));

        toNext();
        consume(TokenType.RIGHT_BRACE, "Expected token '}'");

        ifBlock = new BlockNode(stmts);
        
        Token reportToken = previous();
        toNext();
        if (!match(TokenType.ELSE)){
            throw error(reportToken, "'else' block required for piecewise function declaration");
        }
        toNext();

        if (match(TokenType.IF)){
            elseBlock = piecewise();
        } else if (match(TokenType.LEFT_BRACE)){
            List<Stmt> stmts1 = new ArrayList<>();
            stmts1.add(new ReturnNode(expression()));
            if (match(TokenType.RIGHT_BRACE)){
                elseBlock = new BlockNode(stmts1);
            } else {
                System.err.println("piecewise error, missing right curly brace");
                return null;
            }
        } else {
            throw error(peek(), "Expected block or if-else chain after token 'else'");
        }

        return new IfNode(condition, ifBlock, elseBlock);
    }

    // checks whether the current token is a while or if keyword and accordingly returns a WhileNode or IfNode, otherwise calls expression() and returns an ExpressionStatementNode
    public Stmt statement(){
        if (match(TokenType.IF)){
            Stmt ifBlock = null;
            Stmt elseBlock = null;
            Expr condition = null;

            try {
                condition = expression();
                toNext();
                consume(TokenType.LEFT_BRACE, "Expected token '{' after if condition");
            } catch (ParseError e){
                while ((current + 1 < tokens.size()) && !check(TokenType.LEFT_BRACE) && !check(TokenType.RIGHT_BRACE)) {
                    advance();
                }
                if (!match(TokenType.LEFT_BRACE)) {
                    throw e;
                }
            }
            
            ifBlock = block();
            
            toNext();
            if (match(TokenType.ELSE)){
                Token elseToken = previous();
                toNext();
                if (check(TokenType.IF)){
                    elseBlock = statement();
                } else if (match(TokenType.LEFT_BRACE)){
                    elseBlock = block();
                } else {
                    throw error(elseToken, "Expected block or else-if after token 'else'");
                }
            }

            return new IfNode(condition, ifBlock, elseBlock);

        } else if (match(TokenType.WHILE)){
            Stmt block = null;

            Expr condition = expression();

            Token reportToken = peek();

            toNext();

            if (match(TokenType.LEFT_BRACE)){
                block = block();
            } else {
                throw error(reportToken, "Expected block after while condition");
            }

            return new WhileNode(condition, block);
        } else if (match(TokenType.RETURN)){
            
            if (check(TokenType.NEWLINE) || check(TokenType.EOF)) {
                return new ReturnNode(null);
            }
            return new ReturnNode(expression());
        } else if (match(TokenType.FOR)){
            
            Stmt block = null;
            Expr condition = null;


            Token variable = consume(TokenType.IDENTIFIER, "Expected variable identifier");

            if (!match(TokenType.IN)){
                throw error(peek(), "Expected keyword 'in' after for loop variable");
            }
            Expr range = expression();
            if (match(TokenType.WHERE)){
                condition = expression();
            }

            Token reportToken = peek();

            toNext();

            if (match(TokenType.LEFT_BRACE)){
                block = block();
            } else {
                throw error(reportToken, "Expected block after for loop statement");
            }

            return new ForNode(variable, range, (BlockNode)block, condition);
        } else if (match(TokenType.BREAK)){
            return new BreakNode(previous());
        } else if (match(TokenType.CONTINUE)){
            return new ContinueNode(previous());
        } else {
            Stmt stmt = new ExpressionStatementNode(expression());
            if (match(TokenType.NEWLINE, TokenType.EOF) || check(TokenType.RIGHT_BRACE)){
                return stmt;
            } else {
                throw error(peek(), "expected newline after statement");
            }
        }
    }
    

    // Recursive tree for parsing exrpessions

    // for now passes straight through to and returns assignment()
    public Expr expression(){
        return assignment();
    }

    // parses expressions for variable assignment, returning an AssignmentNode, otherwise returns comparison()
    public Expr assignment(){
        Expr expr = logicalOr();
        if (match(TokenType.EQUAL)){
            Token modifier = previous();
            Expr value = expression();
            if (expr instanceof VariableNode || expr instanceof IndexNode){
                return new AssignmentNode(expr, modifier, value);
            } else {
                throw error(modifier, "Expected variable or indexed array for value assignment");
            }
        } else if (match(TokenType.PLUS_EQUAL, TokenType.MINUS_EQUAL, TokenType.STAR_EQUAL, TokenType.SLASH_EQUAL, TokenType.MOD_EQUAL, TokenType.EXPONENT_EQUAL, TokenType.AT_EQUAL)){
            Token modifier = previous();
            Expr value = expression();
            if (expr instanceof VariableNode || expr instanceof IndexNode){
                if (modifier.type == TokenType.PLUS_EQUAL){
                    return new AssignmentNode(expr, modifier, new BinaryNode(expr, new GroupingNode(value), new Token("+", TokenType.PLUS, null, modifier.line, modifier.column)));
                } else if (modifier.type == TokenType.MINUS_EQUAL){
                    return new AssignmentNode(expr, modifier, new BinaryNode(expr, new GroupingNode(value), new Token("-", TokenType.MINUS, null, modifier.line, modifier.column)));
                } else if (modifier.type == TokenType.STAR_EQUAL){
                    return new AssignmentNode(expr, modifier, new BinaryNode(expr, new GroupingNode(value), new Token("*", TokenType.STAR, null, modifier.line, modifier.column)));
                } else if (modifier.type == TokenType.SLASH_EQUAL){
                    return new AssignmentNode(expr, modifier, new BinaryNode(expr, new GroupingNode(value), new Token("/", TokenType.SLASH, null, modifier.line, modifier.column)));
                } else if (modifier.type == TokenType.MOD_EQUAL){
                    return new AssignmentNode(expr, modifier, new BinaryNode(expr, new GroupingNode(value), new Token("%", TokenType.MOD, null, modifier.line, modifier.column)));
                } else if (modifier.type == TokenType.EXPONENT_EQUAL){
                    return new AssignmentNode(expr, modifier, new BinaryNode(expr, new GroupingNode(value), new Token("^", TokenType.EXPONENT, null, modifier.line, modifier.column)));
                } else if (modifier.type == TokenType.AT_EQUAL){
                    return new AssignmentNode(expr, modifier, new BinaryNode(expr, new GroupingNode(value), new Token("@", TokenType.AT, null, modifier.line, modifier.column)));
                }
            } else {
                throw error(modifier, "Expected variable or indexed array for value assignment");
            }
        }
        return expr;
    }

    // parses expressions for the OR logical operator, returning a BinaryNode, otherwise returns logicalAnd
    public Expr logicalOr(){
        Expr expr = logicalAnd();
        while (match(TokenType.OR)){
            Token operator = previous();
            Expr right = logicalAnd();
            expr = new BinaryNode(expr, right, operator);
        }
        return expr;
    }

    // parses expressions for the AND logical operator, returning a BinaryNode, otherwise returns logicalAnd
    public Expr logicalAnd(){
        Expr expr = comparison();
        while (match(TokenType.AND)){
            Token operator = previous();
            Expr right = comparison();
            expr = new BinaryNode(expr, right, operator);
        }
        return expr;
    }

    // parses expressions for comparisons, returning a BinaryNode with a comparison operator, otherwise returns term()
    public Expr comparison(){
        Expr expr = range();
        while(match(TokenType.GREATER, TokenType.GREATER_EQUAL, TokenType.EQUAL_EQUAL, TokenType.LESS_EQUAL, TokenType.LESS, TokenType.NOT_EQUAL)){
            Token operator = previous();
            Expr right = range();
            expr = new BinaryNode(expr, right, operator);
        }
        return expr;
    }

    public Expr range(){
        Expr expr = term();
        while(match(TokenType.ELLIPSES)){
            Expr right = term();
            expr = new RangeNode(expr, right);
        }
        return expr;
    }

    // parses expressions for binary arithmetic with addition or subtraction, returning a BinaryNode, otherwise returns factor()
    public Expr term(){
        Expr expr = factor();

        while (match(TokenType.PLUS, TokenType.MINUS)){
            Token operator = previous();
            Expr right = factor();
            expr = new BinaryNode(expr, right, operator);
        }

        return expr;
    }

    // parses expressions for binary arithmetic with multiplication, division, or modulus, returning a BinaryNode, otherwise returns unary() (higher priority than addition and subtraction in term())
    public Expr factor(){
        Expr expr = unary();

        while (match(TokenType.STAR, TokenType.SLASH, TokenType.MOD, TokenType.AT)){
            Token operator = previous();
            Expr right = unary();
            expr = new BinaryNode(expr, right, operator);
        }

        return expr;
    }

    // parses expressions to check whether it has a unary operator (e.g. ! or -) and recursively calls itself if necessary, returning a UnaryNode, otherwise returning call()
    public Expr unary(){

        if (match(TokenType.MINUS, TokenType.NOT)){
            Token operator = previous();
            Expr right = unary();
            return new UnaryNode(right, operator);
        }

        return exponent();
    }

    public Expr exponent(){
        Expr expr = call();

        while (match(TokenType.EXPONENT)){
            Token operator = previous();
            Expr right = unary();
            expr = new BinaryNode(expr, right, operator);
        }

        return expr;
    }

    // parses expressions to check whether it is a function call and creating and returning a CallNode accordingly, otherwise returns primary()
    public Expr call(){
        Expr expr = primary();
    
        while (check(TokenType.LEFT_BRACK) || check(TokenType.LEFT_PAREN)){
            if (match(TokenType.LEFT_PAREN)){
                List<Expr> arguments = new ArrayList<>();
                while(!check(TokenType.RIGHT_PAREN)){
                    if(match(TokenType.COMMA)){
                        continue;
                    } else {
                        arguments.add(expression());
                    }
                }

                if (match(TokenType.RIGHT_PAREN)){
                    expr = new CallNode(expr, arguments);
                }else {
                    System.err.println("Temp error message call() (right paren)");
                    return null;
                }

            } else if (match(TokenType.LEFT_BRACK)){
                Expr index = expression();

                if (match(TokenType.RIGHT_BRACK)){
                    expr = new IndexNode(expr, index);
                }else {
                    System.err.println("Temp error message call() (right paren)");
                    return null;
                }

            }if (peek().type == TokenType.DOT){
                
                Token packageVar = previous();
                if (current+1 < tokens.size()){
                    current++;
                } else {
                    System.err.println("Need expression after dot call");
                }
                if (match(TokenType.IDENTIFIER)){
                    Token name = previous();
                    if (match(TokenType.LEFT_PAREN)){
                        List<Expr> arguments = new ArrayList<>();
                        while(!check(TokenType.RIGHT_PAREN)){
                            if(match(TokenType.COMMA)){
                                continue;
                            } else {
                                arguments.add(expression());
                            }
                        }

                        if (match(TokenType.RIGHT_PAREN)){
                            expr = new VariableNode(new Token(packageVar.lexeme + "__" + name.lexeme, TokenType.IDENTIFIER, null, name.line, name.column));
                            expr = new CallNode(expr, arguments);
                        } else {
                            System.err.println("Temp error message call() (right paren)");
                            return null;
                        }
                    }
                }
                
            }
        }
        if (peek().type == TokenType.DOT){
                
                Token packageVar = previous();
                if (current+1 < tokens.size()){
                    current++;
                } else {
                    System.err.println("Need expression after dot call");
                }
                if (match(TokenType.IDENTIFIER)){
                    Token name = previous();
                    if (match(TokenType.LEFT_PAREN)){
                        List<Expr> arguments = new ArrayList<>();
                        while(!check(TokenType.RIGHT_PAREN)){
                            if(match(TokenType.COMMA)){
                                continue;
                            } else {
                                arguments.add(expression());
                            }
                        }

                        if (match(TokenType.RIGHT_PAREN)){
                            expr = new VariableNode(new Token(packageVar.lexeme + "__" + name.lexeme, TokenType.IDENTIFIER, null, name.line, name.column));
                            expr = new CallNode(expr, arguments);
                        } else {
                            System.err.println("Temp error message call() (right paren)");
                            return null;
                        }
                    }
                }
                
            }
        return expr;

    }

    // parses expressions to return raw literals or variables
    public Expr primary(){
        if (match(TokenType.NUMBER, TokenType.STRING, TokenType.BOOLEAN, TokenType.NULL)){
            if (previous().type == TokenType.NULL){
                return new NullLiteralNode();
            }
            return new LiteralNode(previous().literal);
        } else if (match(TokenType.IDENTIFIER)){
            return new VariableNode(previous());
        } else if (match(TokenType.LEFT_PAREN)){
            GroupingNode node = new GroupingNode(expression());
            if (match(TokenType.RIGHT_PAREN)){
                return node;
            } else {
                throw error(peek(), "Expected token ')'");
            }
        } else if (match(TokenType.LEFT_BRACK)){
            if (match(TokenType.RIGHT_BRACK)){
                return new ListNode();
            }
            List<Expr> elements = new ArrayList<>();
            while(!check(TokenType.RIGHT_BRACK)){
                if(match(TokenType.COMMA, TokenType.NEWLINE)){
                    continue;
                } else {
                    elements.add(expression());
                }
            }

            if (match(TokenType.RIGHT_BRACK)){
                return new ListNode(elements);
            }else {
                throw error(peek(), "Expected token ']'");
            }

        } else {
            if (peek().type == TokenType.NEWLINE){
                throw error(peek(), "Unexpected newline");
            }
            throw error(peek(), "Unexpected token '" + peek().lexeme + "'");
        }
    }

    // parses the statements within a block ({}) and returns BlockNode with attribute List<Stmt> with the block contents
    public BlockNode block(){
        List<Stmt> statements = new ArrayList<>();

        while(!check(TokenType.RIGHT_BRACE) && !check(TokenType.EOF)){
            if (match(TokenType.NEWLINE)){
                continue;
            } else {
                statements.add(declaration());
            }
        }
        if(match(TokenType.RIGHT_BRACE)){
            return new BlockNode(statements);
        } else {
            System.err.println("Temp error block()");
            return null;
        }
        
    }


    // navigational helper methods for iterating through the token list
    public Token peek(){
        return tokens.get(current);
    }

    public Token previous(){
        return tokens.get(current - 1);
    }

    public Token advance(){
        if (peek().type != TokenType.EOF){
            return tokens.get(current++);
        } else {
            return peek();
        }
    }

    public boolean check(TokenType type){
        return peek().type == type;
    }

    public boolean match(TokenType... types){
        for (TokenType type : types){
            if (check(type)){
                advance();
                return true;
            }
        }
        return false;
    }

    // error handling helpers
    public ParseError error(Token token, String message){
        reporter.report(ErrorPhase.PARSER, token, message);
        return new ParseError();
    }

    public ParseError error(Token token, String message, String hint){
        reporter.report(ErrorPhase.PARSER, token, message, hint);
        return new ParseError();
    }

    public void synchronize(){
        if (!(current+1 > tokens.size()-1)){
            advance();
        }
        while (!List.of(TokenType.LET, TokenType.FUNCTION, TokenType.IF, TokenType.WHILE, TokenType.FOR, TokenType.IMPORT, TokenType.RETURN, TokenType.EOF, TokenType.NEWLINE, TokenType.RIGHT_BRACE).contains(peek().type)){
            advance();
        }
        if (peek().type == TokenType.RIGHT_BRACE) {advance();}
    }

    public Token consume(TokenType type, String message){
        if (check(type)){
            return advance();
        }
        throw error(peek(), message);
    }

    public void toNext(){
        while (match(TokenType.NEWLINE)) {}
    }
}
