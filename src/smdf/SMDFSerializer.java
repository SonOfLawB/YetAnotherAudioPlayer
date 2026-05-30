package smdf;

public interface SMDFSerializer<T>
{
   T fromSMDFReader(SMDFReader reader);
    void toSMDFWriter(T object, SMDFWriter writer);

}
