package ast;

import types.Type;
import types.TypeClass;
import types.TypeClassVarDec;
import types.TypeFunction;
import types.TypeList;
import symboltable.SymbolTable;

public class AstFuncDec extends AstDec
{
	public AstType returnType;
	public String name;
	public AstParamList params;   // nullable — null means zero parameters
	public AstStmtList body;

	// the enclosing function/method's return type, for AstStmtReturn to check against.
	// functions can't nest so a single static field is enough
	public static Type currentReturnType = null;

	public AstFuncDec(AstType returnType, String name, AstParamList params, AstStmtList body, int line)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		this.returnType = returnType;
		this.name = name;
		this.params = params;
		this.body = body;
		this.line = line;

		if (params == null)
			System.out.print("====================== funcDec -> type ID LPAREN RPAREN LBRACE stmts RBRACE\n");
		else
			System.out.print("====================== funcDec -> type ID LPAREN paramList RPAREN LBRACE stmts RBRACE\n");
	}

	// overrides AstNode.semantMe()
	public Type semantMe()
	{
		TypeClass currentClass = AstClassDec.currentClass;

		// resolve the signature  before touching any scope
		Type resolvedReturnType = returnType.semantMe();

		TypeList paramTypeList = null;
		java.util.List<Type> resolvedParamTypes = null;
		if (params != null)
		{
			resolvedParamTypes = new java.util.ArrayList<Type>();
			for (int i = 0; i < params.params.size(); i++)
				resolvedParamTypes.add(params.params.get(i).type.semantMe());
			for (int i = resolvedParamTypes.size() - 1; i >= 0; i--)
				paramTypeList = new TypeList(resolvedParamTypes.get(i), paramTypeList);
		}
		TypeFunction funcType = new TypeFunction(resolvedReturnType, name, paramTypeList);

		if (currentClass != null)
		{
			// this is a method - check override/overload/shadow rules
			if (currentClass.ownMember(name) != null)
				throw new SemanticException("name already declared in this class: " + name, line);

			TypeClassVarDec ancestorMember = (currentClass.father != null) ? currentClass.father.findMember(name) : null;
			if (ancestorMember != null)
			{
				if (!(ancestorMember.t instanceof TypeFunction))
					throw new SemanticException("method name already used by a field in a superclass: " + name, line);
				if (!funcType.sameSignature((TypeFunction) ancestorMember.t))
					throw new SemanticException("overriding method must match the superclass signature exactly: " + name, line);
				// else: legal override
			}

			currentClass.addMember(new TypeClassVarDec(funcType, name));
		}
		else
		{
			// free function - no overriding, just the usual scope-local duplicate check
			if (SymbolTable.getInstance().isDeclaredInCurrentScope(name))
				throw new SemanticException("name already declared: " + name, line);
		}

		// enter before opening our own scope, so recursive calls resolve - enterMember
		// for a method, so resolveTypeName can still skip past a name collision
		if (currentClass != null)
			SymbolTable.getInstance().enterMember(name, funcType);
		else
			SymbolTable.getInstance().enter(name, funcType);

		SymbolTable.getInstance().beginScope();

		if (params != null) params.semantMe(resolvedParamTypes);

		Type prevReturnType = currentReturnType;
		currentReturnType = resolvedReturnType;

		// a method's own BODY is never "the class's field list" - any AstVarDec in
		// here is a local declaration, even if it shares a name with one of our
		// fields (legal shadowing, same as a nested if/while block). Null currentClass
		// out for the body only, so AstVarDec doesn't wrongly treat a local var as a
		// field-redeclaration attempt against currentClass.findMember(...)
		TypeClass prevClass = AstClassDec.currentClass;
		AstClassDec.currentClass = null;

		body.semantMe();

		AstClassDec.currentClass = prevClass;
		currentReturnType = prevReturnType;

		SymbolTable.getInstance().endScope();

		return null;
	}

	public void printMe()
	{
		System.out.format("AST NODE FUNC DEC( %s )\n", name);

		returnType.printMe();
		if (params != null) params.printMe();
		body.printMe();

		AstGraphviz.getInstance().logNode(serialNumber, String.format("FUNC\nDEC\n(%s)", name));
		AstGraphviz.getInstance().logEdge(serialNumber, returnType.serialNumber);
		if (params != null) AstGraphviz.getInstance().logEdge(serialNumber, params.serialNumber);
		AstGraphviz.getInstance().logEdge(serialNumber, body.serialNumber);
	}
}
