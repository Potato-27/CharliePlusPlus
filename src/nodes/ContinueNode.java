package nodes;
import lexer.*;

public class ContinueNode implements Stmt {
    public final Token keyword;

    public ContinueNode(Token keyword){
        this.keyword = keyword;
    }
}
