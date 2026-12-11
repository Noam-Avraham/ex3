package ast;
import java.util.ArrayList;
import java.util.List;
import types.Type;

public class AstArgList extends AstNode
{
	public List<AstExp> args = new ArrayList<AstExp>();

	public AstArgList(AstExp first, int line)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.line = line;
		args.add(first);
		System.out.print("====================== argList -> exp\n");
	}

	public AstArgList addArg(AstExp e)
	{
		args.add(e);
		System.out.print("====================== argList -> argList COMMA exp\n");
		return this;
	}

	// overrides AstNode.semantMe()
	// not actually called by AstCallExp, which checks each arg against its matching
	// param type directly (args.args.get(i)) - kept for consistency with other list
	// wrapper nodes, and usable standalone if ever needed
	public Type semantMe()
	{
		for (AstExp e : args) e.semantMe();
		return null;
	}

	public void printMe()
	{
		System.out.print("AST NODE ARG LIST\n");
		for (AstExp e : args) e.printMe();

		AstGraphviz.getInstance().logNode(serialNumber, "ARG\nLIST");
		for (AstExp e : args) AstGraphviz.getInstance().logEdge(serialNumber, e.serialNumber);
	}
}
