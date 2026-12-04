import lexer.*;
import nodes.*;
import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class Parser {
    public List<Token> tokens;
    private Set<String> funNames = new HashSet<>(Set.of("print", "inputString", "inputNum", "ln", "log", 
        "sin", "cos", "tan", "arcsin", "arccos", "arctan", "int", "floor"
    ));

    private int current = 0;
    
    public Parser(List<Token> tokens){
        this.tokens = tokens;
    }

    // primary method called on the instantiated object, returning the list of nodes in which the file has been parsed to, iterates through the tokens from the lexer
    public List<Stmt> parse(){
        for (int i = 0; i < tokens.size(); i++){
            if (tokens.get(i).type == TokenType.FUNCTION && i + 1 < tokens.size()){
                funNames.add(tokens.get(i+1).lexeme);
            }
        }
        List<Token> newTokens = new ArrayList<>();


        for (int i = 0; i < tokens.size(); i++){
            newTokens.add(tokens.get(i));
            if (i + 1 < tokens.size()){
                if (tokens.get(i).type == TokenType.NUMBER && tokens.get(i+1).type == TokenType.LEFT_PAREN){
                    newTokens.add(new Token("*", TokenType.STAR, null, tokens.get(i).line));
                }
                //if (tokens.get(i).type == TokenType.IDENTIFIER && tokens.get(i+1).type == TokenType.LEFT_PAREN && !funNames.contains(tokens.get(i).lexeme)){
                //    newTokens.add(new Token("*", TokenType.STAR, null, tokens.get(i).line));
                //}
                if (tokens.get(i).type == TokenType.RIGHT_PAREN && (tokens.get(i+1).type == TokenType.NUMBER || tokens.get(i+1).type == TokenType.IDENTIFIER || tokens.get(i+1).type == TokenType.LEFT_PAREN)){
                    newTokens.add(new Token("*", TokenType.STAR, null, tokens.get(i).line));
                }
                if (tokens.get(i).type == TokenType.NUMBER && tokens.get(i+1).type == TokenType.IDENTIFIER){
                    newTokens.add(new Token("*", TokenType.STAR, null, tokens.get(i).line));
                }
            }
            
        }
        tokens = newTokens;


        
        List<Stmt> statements = new ArrayList<>();

        while (peek().type != TokenType.EOF){
            if (match(TokenType.NEWLINE)){
                continue;
            } else {
                statements.add(declaration());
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
                System.err.println("Expected identifier after import on line " + tokens.get(current).line);
                return null;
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
            System.err.println("Temp error message varDeclaration()");
            return null;
        }

        if (match(TokenType.EQUAL)){
            initializer = expression();
        } else if (match(TokenType.NEWLINE, TokenType.EOF)){
            return new VarDeclNode(name);
        } else {
            System.err.println("Temp error message");
            return null;
        }

        if (match(TokenType.NEWLINE, TokenType.EOF)){
            return new VarDeclNode(name, initializer);
        } else {
            return null;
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
            System.err.println("Temp error message funDeclaration() (identifier)");
            return null;
        }

        if (check(TokenType.LEFT_PAREN)){
            advance();
        } else {
            System.err.println("Temp error message funDeclaration() (left paren)");
            return null;
        }

        if (check(TokenType.RIGHT_PAREN)){
            advance();
        } else if (match(TokenType.IDENTIFIER)){
            parameters.add(previous());
            while (!check(TokenType.RIGHT_PAREN)){
                if (match(TokenType.COMMA)){
                    continue;
                } else if (match(TokenType.IDENTIFIER)){
                    parameters.add(previous());
                }
            }
            advance();
        } else {
            System.err.println("Temp error message funDeclaration() (right paren)");
            return null;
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
            System.err.println("Temp error message funDeclaration() (brace)");
            return null;
        }

        return new FunDeclNode(name, block, parameters);
    }

    // parses piecewise single-line functions declarations 
    public Stmt piecewise(){

        Stmt ifBlock = null;
        Stmt elseBlock = null;

        Expr condition = expression();

        if (match(TokenType.LEFT_BRACE)){
            List<Stmt> stmts = new ArrayList<>();
            stmts.add(new ReturnNode(expression()));
            if (match(TokenType.RIGHT_BRACE)){
                ifBlock = new BlockNode(stmts);
            } else {
                System.err.println("piecewise error, missing right curly brace");
                return null;
            }
        } else {
            System.err.println("Temp error message statement() (IF2)");
            return null;
        }

        if (match(TokenType.ELSE)){
            if (match(TokenType.IF)){
                elseBlock = piecewise();
            } else if (match(TokenType.LEFT_BRACE)){
                List<Stmt> stmts = new ArrayList<>();
                stmts.add(new ReturnNode(expression()));
                if (match(TokenType.RIGHT_BRACE)){
                    elseBlock = new BlockNode(stmts);
                } else {
                    System.err.println("piecewise error, missing right curly brace");
                    return null;
                }
            } else {
                System.err.println("Temp error message statement() (ELSE)");
                return null;
            }
        } else {
            System.err.println("piecewise error, missing else statement");
            return null;
        }


        return new IfNode(condition, ifBlock, elseBlock);

        


    }

    // checks whether the current token is a while or if keyword and accordingly returns a WhileNode or IfNode, otherwise calls expression() and returns an ExpressionStatementNode
    public Stmt statement(){
        if (match(TokenType.IF)){
            Stmt ifBlock = null;
            Stmt elseBlock = null;

            Expr condition = expression();

            if (match(TokenType.LEFT_BRACE)){
                ifBlock = block();
            } else {
                System.err.println("Temp error message statement() (IF2)");
                return null;
            }

            if (match(TokenType.ELSE)){
                if (check(TokenType.IF)){
                    elseBlock = statement();
                } else if (match(TokenType.LEFT_BRACE)){
                    elseBlock = block();
                } else {
                    System.err.println("Temp error message statement() (ELSE)");
                    return null;
                }
            }

            return new IfNode(condition, ifBlock, elseBlock);

        } else if (match(TokenType.WHILE)){
            Stmt block = null;

            Expr condition = expression();

            if (match(TokenType.LEFT_BRACE)){
                block = block();
            } else {
                System.err.println("Temp error message statement() (WHILE2)");
                return null;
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
            Token variable = advance();
            if (!match(TokenType.IN)){
                System.err.println("Missing token IN");
                return null;
            }
            Expr range = expression();
            if (match(TokenType.WHERE)){
                condition = expression();
            }

            if (match(TokenType.LEFT_BRACE)){
                block = block();
            } else {
                System.err.println("Temp error message statement() (FOR)");
                return null;
            }

            return new ForNode(variable, range, (BlockNode)block, condition);
        } else {
            Stmt stmt = new ExpressionStatementNode(expression());
            if (match(TokenType.NEWLINE, TokenType.EOF) || check(TokenType.RIGHT_BRACE)){
                return stmt;
            } else {
                System.err.println("Temp error message statement() (else)");
                return null;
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
                System.err.println("Temp error message assignment() (variable)");
                return null;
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
                            expr = new VariableNode(new Token(packageVar.lexeme + "__" + name.lexeme, TokenType.IDENTIFIER, null, name.line));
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
                            expr = new VariableNode(new Token(packageVar.lexeme + "__" + name.lexeme, TokenType.IDENTIFIER, null, name.line));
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
                System.err.println("Missing right parenthesis for grouping statement");
                return null;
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
                System.err.println("Temp error message primary() (right bracket)");
                return null;
            }

        } else {
            System.err.println("Temp error message in primary(): Stuck on token " + peek().type + " with text '" + peek().lexeme + "' on line: " + peek().line);
            return null;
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
}
