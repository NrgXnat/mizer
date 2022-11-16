package org.nrg.dicom.mizer.tags;

import org.apache.commons.lang3.ArrayUtils;
import org.dcm4che2.util.TagUtils;
import org.nrg.dicom.mizer.objects.DicomObjectI;

import javax.annotation.Nullable;

public class TagPathFactory {
    public static TagPath newInstance( int tag, @Nullable DicomObjectI dobj) {
        TagPath tagPath = new TagPath();
        tagPath.addTag( newTag( tag, dobj));
        return tagPath;
    }

    public static TagPath newInstance( int[] tags, @Nullable DicomObjectI dobj) {
        TagPath tagPath = new TagPath();
        addToTagPath( tags, dobj, tagPath);
        return tagPath;
    }

    private static void addToTagPath(int[] tags, @Nullable DicomObjectI dobj, TagPath tagPath) {
        switch (tags.length) {
            case 0:
                break;
            case 1:
                tagPath.addTag( newTag( tags[0], dobj));
                break;
            default:
                tagPath.addTag( new TagSequence( newTag( tags[0], dobj), tags[1]));
                addToTagPath(ArrayUtils.subarray( tags, 2, tags.length), dobj, tagPath);
                break;
        }
    }

    private static Tag newTag(int tag, @Nullable DicomObjectI dobj) {
        if(TagUtils.isPrivateDataElement( tag)) {
            return new TagPrivate( tag, getPrivateCreatorID( tag, dobj));
        }
        else if( TagUtils.isPrivateCreatorDataElement( tag)) {
            return new TagPrivateCreator( tag, getPrivateCreatorID( tag, dobj));
        }
        else {
            return new TagPublic( tag);
        }
    }

    private static String getPrivateCreatorID( int tag, @Nullable DicomObjectI dobj) {
        if( TagUtils.isPrivateCreatorDataElement( tag)) {
            return (dobj != null) ? dobj.getString( tag): null;
        }
        else {
            return (dobj != null) ? dobj.getPrivateCreator(tag) : null;
        }
    }
}
