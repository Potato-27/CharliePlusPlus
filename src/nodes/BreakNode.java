package nodes;
import lexer.*;

public class BreakNode implements Stmt {
    public final Token keyword;

    public BreakNode(Token keyword){
        this.keyword = keyword;
    }
}
