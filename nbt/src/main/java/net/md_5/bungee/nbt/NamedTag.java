package net.md_5.bungee.nbt;

import com.google.common.base.Preconditions;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.md_5.bungee.nbt.limit.NBTLimiter;
import net.md_5.bungee.nbt.type.CompoundTag;
import net.md_5.bungee.nbt.type.EndTag;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NamedTag implements Tag
{

    private String name;
    private TypedTag tag;

    /**
     * Reads the data of the {@link DataInput} and parses it into this
     * {@link NamedTag}.
     *
     * @param input input to read from
     * @param limiter limitation of the read data
     */
    @Override
    public void read(DataInput input, NBTLimiter limiter) throws IOException
    {
        byte type = input.readByte();
        if ( type == Tag.END )
        {
            // vanilla does not read a name for end tags
            name = "";
            tag = EndTag.INSTANCE;
            return;
        }
        // vanilla skips the root name without accounting it
        name = input.readUTF();
        tag = Tag.readById( type, input, limiter );
    }

    /**
     * Write this {@link NamedTag} into a {@link DataOutput}.
     *
     * @param output the output to write to
     */
    @Override
    public void write(DataOutput output) throws IOException
    {
        Preconditions.checkNotNull( name, "name cannot be null" );
        Preconditions.checkNotNull( tag, "tag cannot be null" );

        output.writeByte( tag.getId() );
        if ( tag.getId() != Tag.END )
        {
            CompoundTag.writeString( name, output );
            tag.write( output );
        }
    }
}
