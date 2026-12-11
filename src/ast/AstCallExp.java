package ast;

import types.Type;
import types.TypeClass;
import types.TypeClassVarDec;
import types.TypeFunction;
import types.TypeList;
import symboltable.SymbolTable;

public class AstCallExp extends AstExp
{
	public AstVar receiver;   // nullable — null means a bare call like foo(), not obj.foo()
	public String funcName;
	public AstArgList args;   // nullable — null means zero arguments

	public AstCallExp(AstVar receiver, String funcName, AstArgList args, int line)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.receiver = receiver;
		this.funcName = funcName;
		this.args = args;
		this.line = line;

		if (receiver == null && args == null)
			System.out.print("====================== callExp -> ID LPAREN RPAREN\n");
		else if (receiver == null && args != null)
			System.out.print("====================== callExp -> ID LPAREN argList RPAREN\n");
		else if (receiver != null && args == null)
			System.out.print("====================== callExp -> var DOT ID LPAREN RPAREN\n");
		else
			System.out.print("====================== callExp -> var DOT ID LPAREN argList RPAREN\n");
	}

	// overrides AstNode.semantMe()
	public Type semantMe()
	{
		TypeFunction funcType;

		if (receiver == null)
		{
			// foo(...). Resolved via normal scope search - this naturally
			// covers an unqualified call to the enclosing class's own method too
			Type t = SymbolTable.getInstance().find(funcName);
			if (!(t instanceof TypeFunction))
				throw new SemanticException("undefined function: " + funcName, line);
			funcType = (TypeFunction) t;
		}
		else
		{
			// v.f(...): v must be a class type, f must be a method of it or an ancestor
			Type receiverType = receiver.semantMe();
			if (!(receiverType instanceof TypeClass))
				throw new SemanticException("left side of '.' must be a class type", line);

			TypeClassVarDec member = ((TypeClass) receiverType).findMember(funcName);
			if (member == null || !(member.t instanceof TypeFunction))
				throw new SemanticException("undefined method: " + funcName, line);

			funcType = (TypeFunction) member.t;
		}

		// argument count must match, then each argument checked in order against its param
		int argCount = (args != null) ? args.args.size() : 0;
		int paramCount = 0;
		for (TypeList p = funcType.params; p != null; p = p.tail) paramCount++;

		if (argCount != paramCount)
			throw new SemanticException("wrong number of arguments in call to " + funcName, line);

		TypeList paramType = funcType.params;
		for (int i = 0; i < argCount; i++)
		{
			Type argType = args.args.get(i).semantMe();
			if (!paramType.head.isAssignableFrom(argType))
				throw new SemanticException("argument type mismatch in call to " + funcName, line);
			paramType = paramType.tail;
		}

		return funcType.returnType;
	}

	public void printMe()
	{
		System.out.format("AST NODE CALL EXP( %s )\n", funcName);

		if (receiver != null) receiver.printMe();
		if (args != null) args.printMe();

		AstGraphviz.getInstance().logNode(serialNumber, String.format("CALL\n(%s)", funcName));
		if (receiver != null) AstGraphviz.getInstance().logEdge(serialNumber, receiver.serialNumber);
		if (args != null) AstGraphviz.getInstance().logEdge(serialNumber, args.serialNumber);
	}
}
