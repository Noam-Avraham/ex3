package ast;
import java.util.ArrayList;
import java.util.List;
import types.Type;

public class AstParamList extends AstNode
{
	public List<AstParam> params = new ArrayList<AstParam>();

	public AstParamList(AstParam first, int line)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.line = line;
		params.add(first);
		System.out.print("====================== paramList -> param\n");
	}

	public AstParamList addP(AstParam p)
	{
		params.add(p);
		System.out.print("====================== paramList -> paramList COMMA param\n");
		return this;
	}

	// overrides AstNode.semantMe() - only a fallback; AstFuncDec calls semantMe(List<Type>) instead
	public Type semantMe()
	{
		for (AstParam p : params) p.semantMe();
		return null;
	}

	// takes the param types AstFuncDec already resolved for the signature (same order as
	// params), so each AstParam doesn't re-resolve its own type 
	public Type semantMe(java.util.List<Type> resolvedTypes)
	{
		for (int i = 0; i < params.size(); i++)
			params.get(i).semantMe(resolvedTypes.get(i));
		return null;
	}

	public void printMe()
	{
		System.out.print("AST NODE PARAM LIST\n");
		for (AstParam p : params) p.printMe();

		AstGraphviz.getInstance().logNode(serialNumber, "PARAM\nLIST");
		for (AstParam p : params) AstGraphviz.getInstance().logEdge(serialNumber, p.serialNumber);
	}
}
