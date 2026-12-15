package ast;

import types.Type;
import symboltable.SymbolTable;

public class AstTypeId extends AstType
{
	public String name;

	public AstTypeId(String name, int line)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.name = name;
		this.line = line;
		System.out.format("====================== type -> ID( %s )\n", name);
	}

	// overrides AstNode.semantMe()
	// this is a type position - use resolveTypeName, not findType, so a member/var
	// sharing this name (own or inherited) can't block finding the actual type
	public Type semantMe()
	{
		Type t = SymbolTable.getInstance().resolveTypeName(name);
		if (t == null)
			throw new SemanticException("undefined type: " + name, line);
		return t;
	}

	public void printMe()
	{
		System.out.format("AST NODE TYPE ID( %s )\n", name);
		AstGraphviz.getInstance().logNode(serialNumber, String.format("TYPE\nID\n(%s)", name));
	}
}
