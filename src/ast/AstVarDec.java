package ast;

import types.Type;
import types.TypeClass;
import types.TypeClassVarDec;
import types.TypeVoid;
import symboltable.SymbolTable;

public class AstVarDec extends AstDec
{
	public AstType type;
	public String name;
	public AstExp init;   // nullable — no initializer, exp initializer, or newExp initializer

	public AstVarDec(AstType type, String name, AstExp init, int line)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.type = type;
		this.name = name;
		this.init = init;
		this.line = line;

		if (init == null)
			System.out.print("====================== varDec -> type ID SEMICOLON\n");
		else if (init instanceof AstGeneralExp)
			System.out.print("====================== varDec -> type ID ASSIGN newExp SEMICOLON\n");
		else
			System.out.print("====================== varDec -> type ID ASSIGN exp SEMICOLON\n");
	}

	// overrides AstNode.semantMe()
	public Type semantMe()
	{
		TypeClass currentClass = AstClassDec.currentClass;

		if (currentClass != null)
		{
			// this is a class field, not a global/local variable - fields never override,
			// so any existing member with this name is illegal
			if (currentClass.findMember(name) != null)
				throw new SemanticException("field name already used in this class or a superclass: " + name, line);
		}
		else
		{
			// reject duplicate name in current scope only
			if (SymbolTable.getInstance().isDeclaredInCurrentScope(name))
				throw new SemanticException("name already declared: " + name, line);
		}

		Type declaredType = type.semantMe();

		// void legal as a function's return type, not variable's type
		if (declaredType == TypeVoid.getInstance())
			throw new SemanticException("variable cannot be declared void: " + name, line);

		if (init != null)
		{
			Type initType = init.semantMe();
			if (!declaredType.isAssignableFrom(initType))
				throw new SemanticException("type mismatch in initialization of " + name, line);
		}
		// a field - enterMember, not enter, so resolveTypeName can skip past it
		if (currentClass != null)
		{
			currentClass.addMember(new TypeClassVarDec(declaredType, name));
			SymbolTable.getInstance().enterMember(name, declaredType);
		}
		else
		{
			SymbolTable.getInstance().enter(name, declaredType);
		}
		return null;
	}

	public void printMe()
	{
		System.out.format("AST NODE VAR DEC( %s )\n", name);

		type.printMe();
		if (init != null) init.printMe();

		AstGraphviz.getInstance().logNode(serialNumber, String.format("VAR\nDEC\n(%s)", name));
		AstGraphviz.getInstance().logEdge(serialNumber, type.serialNumber);
		if (init != null) AstGraphviz.getInstance().logEdge(serialNumber, init.serialNumber);
	}
}
