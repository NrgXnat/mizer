/*
 * DicomEdit: TagPath
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.dicom.mizer.tags;

import org.nrg.dicom.mizer.objects.DicomObjectI;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * The primary model for addressing attributes in DICOM objects.
 * A collection of Tags specifying a unique DICOM attribute, or a set of attriubtes if the TagPath contains
 * wildcards.
 *
 */
public class TagPath  implements Comparable<TagPath> {
    private final List<Tag> tags;
    private String path;
    private String regex;
    private static final Logger logger = LoggerFactory.getLogger( TagPath.class);

    private static final String VERBATIM_MODE_CHAR = "\"";
    private static final String ITEMNUMBER_WILDCARD_CHAR = "%";

    public TagPath( TagPath path) {
        this( path.getTags());
    }

    public TagPath() {
        this( new ArrayList<Tag>());
    }

    public TagPath( List<Tag> tags) {
//        this.tags = tags;
        this.tags = new ArrayList<>(tags);
        this.path = null;
        this.regex = null;
    }

    public TagPath(Tag tag) {
        this();
        tags.add(tag);
    }

    public TagPath addTag(Tag tag) {
        path = null;
        regex = null;
        tags.add( tag);
        return this;
    }

    public void addTags( List<Tag> tags) {
        path = null;
        regex = null;
        this.tags.addAll( tags);
    }

    public List<Tag> getTags() {
        return tags;
    }

    public Tag getLastTag() {
        return (tags.size() > 0)? tags.get(tags.size()-1): null;
    }

    public TagPath getParentTagPath() {
        return (tags.size() < 2) ? new TagPath(): new TagPath( tags.subList(0, tags.size() -1));
    }

    /**
     * Return the tag path as an array of integers.
     *
     * [[sequence-tag, item-number] ...] tag
     * Private tags are in the default block.  It is expected that the  private tags will be resolved correctly
     * in the context of a specific dicom object.
     *
     * @return tag path as int array.
     */
    public int[] getTagsAsArray() {
        List<Integer> tagList = new ArrayList<>();

        for( Tag t: tags) {
            if( t instanceof TagSequence) {
                TagSequence ts = (TagSequence) t;
                tagList.add( ts.getTag().asInt());
                tagList.add( ts.getItemNumberAsInt());
            }
            else {
                tagList.add( t.asInt());
//                tagArray.add( 0);
            }
        }

//        int[] array = tagList.stream().mapToInt(i->i).toArray();
        int[] array = copyListToArray( tagList);
        return array;
    }

    /**
     * convert a list of Integers into an int array.
     *
     * This can be done more concisely and generically with 1.8 features.
     * {@code
     *     int[] array = integerList.stream().mapToInt(i->i).toArray();
     * }
     *
     * @param integerList The list of integer objects to convert.
     * @return  int array.
     */
    static public int[] copyListToArray( List<Integer> integerList) {
        int[] intArray = new int[integerList.size()];
        for( int i = 0; i < integerList.size(); i++) {
            intArray[i] = integerList.get(i);
        }
        return intArray;
    }

    /**
     * Return a String representation of this TagPath.
     *
     * @return
     */
    public String getPath() {
        if( path == null) {
            StringBuilder sb = new StringBuilder();
            for (Tag t : tags) {
                sb.append( t.asString()).append(Tag.SEQUENCE_TAG_SEPARATOR);
            }
            sb.setLength(Math.max(sb.length() - 1, 0));
            path = sb.toString();
        }
        return path;
    }

    public int size() {
        return tags.size();
    }
    public boolean isEmpty() { return tags.isEmpty();}

    /**
     * Return a Regular Expression that can be used to match this tagPath against the string
     * representations of other tagPaths.  This regex is used by the isMatch method.
     *
     * @return
     */
    public String getRegex() {
        if (regex == null) regex = computeRegex();
        return regex;
    }

    public boolean isMatch(TagPath testpath) {
        if (regex == null) {
            regex = computeRegex();
        }
//        logger.trace( String.format("test path %s matches %s %s", testpath.getPath(), regex, testpath.getPath().matches(regex)));
        return testpath.getPath().matches(regex);
    }

    public boolean isExtendedMatch(TagPath testpath) {
        if (regex == null) {
            regex = computeRegex();
        }
        regex = regex.endsWith(".*")? regex: regex + ".*";
        return testpath.getPath().matches(regex);
    }

    /**
     * TagPath is singular if all the Tags are singular and the last Tag is not a sequence.
     *
     * @return true if this TagPath is singular.
     */
    public boolean isSingular() {
        boolean singular = true;
        for( Tag t: tags) {
            if ( ! t.isSingular()) {
                singular = false;
                break;
            }
        }
        singular = singular && ! isLastTagSequence();
        return singular;
    }

    private boolean isLastTagSequence() {
        return ( tags.isEmpty())? false: TagSequence.class.isInstance(tags.get(tags.size() - 1));
    }

    /**
     * TagPath is private if any of the tags is private.
     *
     * @return
     */
    public boolean isPrivate() {
        boolean prv = false;
        for( Tag t: tags) {
            if ( t instanceof TagPrivate || t instanceof TagPrivateCreator) {
                prv = true;
                break;
            }
        }
        return prv;
    }

    /**
     * TagPath is a Private Creator ID if the last tag is an instance of TagPrivateCreator.
     *
     * @return
     */
    public boolean isPrivateCreatorID() {
        return (tags.isEmpty())? false: TagPrivateCreator.class.isInstance( tags.get( tags.size()-1));
    }

    /**
     * TagPath is a Sequence if the last tag is an instance of TagSequence.
     *
     * @return
     */
    public boolean isSequence() {
        return (tags.isEmpty())? false: TagSequence.class.isInstance( tags.get( tags.size()-1));
    }

    /**
     * isInPrivateBlock
     *
     * @param pvtCreatorIDTagPath private-creator-id tag defining private block.
     * @return true if this tagPath is in the private block.
     */
    public boolean isInPrivateBlock( TagPath pvtCreatorIDTagPath) {
        if( this.isPrivate() && pvtCreatorIDTagPath.isPrivateCreatorID()) {
            if( this.isInSameItem(pvtCreatorIDTagPath)) {
                TagPrivate thisLastTag = (TagPrivate) getLastTag();
                TagPrivateCreator otherLastTag = (TagPrivateCreator) pvtCreatorIDTagPath.getLastTag();
                if (thisLastTag.isInPrivateCreatorBlock( otherLastTag)) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isInSameItem( TagPath tagPath) {
        return tagPath.getParentTagPath().equals( getParentTagPath());
    }

    public TagPath getExpectedPvtCreatorID() {
        TagPath path = null;
        if( TagPrivate.class.isInstance( getLastTag())) {
            path = new TagPath();
            path.addTags(getParentTagPath().getTags().stream().collect(Collectors.toList()));
            path.addTag( ((TagPrivate) getLastTag()).getExpectedCreatorIDTag());
        }
        return path;
    }

    private String computeRegex() {
        StringBuilder sb = new StringBuilder();
        Iterator<Tag> iterator = tags.iterator();
        Tag thisTag = null, nextTag = null;
        while(iterator.hasNext()) {
            thisTag = (thisTag == null)? iterator.next(): nextTag;
            nextTag = (iterator.hasNext())? iterator.next(): null;

            if( thisTag.isSubsequentTagRequired()) {
                thisTag.setSubsequentTag( nextTag);
            }

            sb.append( thisTag.getRegex());
            // TagSequenceWildCards emit the trailing '/'.
            if( ! ((thisTag instanceof TagSequenceWildcard) || nextTag instanceof TagSequenceWildcard)) {
                sb.append("/");
            }

        }
        if( nextTag != null) {
            sb.append( nextTag.getRegex());
        }
        else {
            if( sb.charAt( sb.length()-1) == '/') {
                sb.setLength(Math.max(sb.length() - 1, 0));
            }
        }
        return sb.toString();
    }

//    private String computeRegex() {
//        StringBuilder sb = new StringBuilder();
//        for( Tag tag: tags) {
//            sb.append( tag.getRegex());
//            // TagSequenceWildCards emit the trailing '/'.
//            if( ! (tag instanceof TagSequenceWildcard)) {
//                sb.append("/");
//            }
//        }
//        // remove a trailing '/'.
//        if( sb.charAt( sb.length()-1) == '/') {
//            sb.setLength(Math.max(sb.length() - 1, 0));
//        }
//        return sb.toString();
//    }

//    private String computeRegex() {
//        StringBuilder sb = new StringBuilder();
//        String[] tokens = getPath().split(VERBATIM_MODE_CHAR);
//        for( int i = 0; i < tokens.length; i++) {
//            if( i % 2 == 0) {
//                sb.append( computeRegex( tokens[i]));
//            }
//            else {
//                sb.append(Pattern.quote( VERBATIM_MODE_CHAR + tokens[i] + VERBATIM_MODE_CHAR));
//            }
//        }
////        return  sb.toString() + ".*";
//        return  sb.toString();
//    }
//
//    private String computeRegex(String s) {
//        StringBuilder sb = new StringBuilder();
//        char[] chars = s.toCharArray();
//        for (char c: chars) {
//            switch (c) {
//                case 'a':
//                case 'A':
//                    sb.append("[aA]");
//                    break;
//                case 'b':
//                case 'B':
//                    sb.append("[bB]");
//                    break;
//                case 'c':
//                case 'C':
//                    sb.append("[cC]");
//                    break;
//                case 'd':
//                case 'D':
//                    sb.append("[dD]");
//                    break;
//                case 'e':
//                case 'E':
//                    sb.append("[eE]");
//                    break;
//                case 'f':
//                case 'F':
//                    sb.append("[fF]");
//                    break;
//                case '.':
//                    sb.append("([0-9a-fA-F]{8}(\\[[0-9]+\\])?\\/){1}");
//                    break;
//                case '?':
//                    sb.append("([0-9a-fA-F]{8}(\\[[0-9]+\\])?\\/)?");
//                    break;
//                case '*':
//                    sb.append("([0-9a-fA-F]{8}(\\[[0-9]+\\])?\\/)*");
//                    break;
//                case '+':
//                    sb.append("([0-9a-fA-F]{8}(\\[[0-9]+\\])?\\/)+");
//                    break;
//                case '/':
//                    sb.append("/");
//                    break;
//                case 'X':
//                case 'x':
//                    sb.append("[0-9a-fA-F]");
//                    break;
//                case '#':
//                    sb.append("[13579bdfBDF]");
//                    break;
//                case '@':
//                    sb.append("[02468aceACE]");
//                    break;
//                case '%':
//                    sb.append("[0-9]+");
//                    break;
//                case '[':
//                    sb.append("\\[");
//                    break;
//                case ']':
////                    sb.append("\\]\\/");
//                    sb.append("\\]");
//                    break;
//                default:
//                    sb.append(c);
//            }
//        }
//        return sb.toString();
//    }

    @Override
    public String toString() {
        return getPath();
    }

    /**
     * Return a String representation of the specified integer tag array.
     *
     * The array is assumed to be tag1, itemnumber1, tag2, itemnumber2, tag3, ....
     * and format is tag1[itemnumber1]/tag2[itemnumber2]/tag3
     *
     * @param ia the tagpath as int array.
     * @return tagpath-formated string represention of int array.
     */
    public static String toString( int[] ia) {
        StringBuilder sb = new StringBuilder();

        for( int i = 0; i < ia.length; i++) {
            if( (i % 2) == 0) {
                sb.append( Integer.toHexString(ia[i]));
            }
            else {
                sb.append("[").append( Integer.toHexString(ia[i])).append("]");
            }
            sb.append("/");
        }
        sb.deleteCharAt( sb.length()-1);

        return sb.toString();
    }

    public Boolean isContainedIn(DicomObjectI dicomObjectI) {
        return null;
    }

    @Override
    public int compareTo(TagPath o) {
        if( tags.size() <= o.getTags().size()) {
            int c = 0;
            for( int i = 0; i < tags.size(); i++) {
                c = tags.get(i).compareTo( o.getTags().get(i));
                if( c != 0) {
                    return c;
                }
            }
            return (tags.size() < o.getTags().size())? -1: 0;
        }
        else {
            return -1 * o.compareTo( this);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TagPath)) return false;
        TagPath tagPath = (TagPath) o;
        return tags.equals(tagPath.tags);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tags);
    }

}
