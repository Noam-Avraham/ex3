package types;

// type of the nil literal
public class TypeNil extends Type
{
	private static TypeNil instance = null;

	protected TypeNil() {}

	// overrides Type.isComparableTo() - nil must be comparable in both directionswith class/array types 
	public boolean isComparableTo(Type other)
	{
		return other instanceof TypeNil || other.isClass() || other.isArray();
	}

	public static TypeNil getInstance()
	{
		if (instance == null)
		{
			instance = new TypeNil();
			instance.name = "nil";
		}
		return instance;
	}
}
