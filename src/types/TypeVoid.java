package types;

public class TypeVoid extends Type
{
	/**************************************/
	/* USUAL SINGLETON IMPLEMENTATION ... */
	/**************************************/
	private static TypeVoid instance = null;

	/*****************************/
	/* PREVENT INSTANTIATION ... */
	/*****************************/
	protected TypeVoid() {}

	/******************************/
	/* GET SINGLETON INSTANCE ... */
	/******************************/
	public static TypeVoid getInstance()
	{
		if (instance == null)
		{
			instance = new TypeVoid();
		}
		return instance;
	}

	// overrides Type.isComparableTo() - void is never a value type, so it is not comparable to anything
	public boolean isComparableTo(Type other)
	{
		return false;
	}
}
