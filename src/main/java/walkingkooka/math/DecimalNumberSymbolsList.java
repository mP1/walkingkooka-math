/*
 * Copyright 2019 Miroslav Pokorny (github.com/mP1)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package walkingkooka.math;

import walkingkooka.collect.list.CsvStringList;
import walkingkooka.collect.list.DelimiterSeparatedValuesKind;
import walkingkooka.collect.list.DelimiterStringList;
import walkingkooka.collect.list.HasCsvStringListPipeStringListSemiColonStringListTsvStringList;
import walkingkooka.collect.list.ImmutableListDefaults;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.list.StringLikeList;
import walkingkooka.collect.list.TsvStringList;
import walkingkooka.text.CharSequences;

import java.util.AbstractList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * A {@link List} that holds nullable {@link DecimalNumberSymbols symbols}.
 */
public final class DecimalNumberSymbolsList extends AbstractList<DecimalNumberSymbols>
    implements ImmutableListDefaults<DecimalNumberSymbolsList, DecimalNumberSymbols>,
    HasCsvStringListPipeStringListSemiColonStringListTsvStringList {

    public static DecimalNumberSymbolsList fromCsvStringList(final CsvStringList csvStringList) {
        Objects.requireNonNull(csvStringList, "csvStringList");

        return fromStringLikeList(
            csvStringList,
            CsvStringList::parse
        );
    }

    public static DecimalNumberSymbolsList fromTsvStringList(final TsvStringList tsvStringList) {
        Objects.requireNonNull(tsvStringList, "tsvStringList");

        return fromStringLikeList(
            tsvStringList,
            TsvStringList::parse
        );
    }

    private static DecimalNumberSymbolsList fromStringLikeList(final StringLikeList stringLikeList,
                                                               final Function<String, StringLikeList> parser) {
        return EMPTY.setElements(
            stringLikeList.stream()
                .map(
                    (final String string) -> CharSequences.isNullOrEmpty(string) ?
                        null :
                        DecimalNumberSymbols.fromStringsLikeList(
                            parser.apply(string)
                        )
                ).collect(Collectors.toList())
        );
    }

    public final static DecimalNumberSymbolsList EMPTY = new DecimalNumberSymbolsList(Lists.empty());

    // @VisibleForTesting
    DecimalNumberSymbolsList(final List<DecimalNumberSymbols> list) {
        super();
        this.list = list;
    }

    @Override
    public DecimalNumberSymbols get(final int index) {
        return this.list.get(index);
    }

    @Override
    public int size() {
        return this.list.size();
    }

    @Override
    public DecimalNumberSymbolsList setElements(final Collection<DecimalNumberSymbols> elements) {
        return (DecimalNumberSymbolsList)
            this.setElementsMaybeCreate(
                elements,
                (final Collection<DecimalNumberSymbols> collection) -> collection instanceof DecimalNumberSymbolsList,
                this::elementCheck,
                this::replaceDecimalNumberSymbols
            );
    }

    @Override
    public DecimalNumberSymbolsList subList(final int from,
                                            final int to) {
        return (DecimalNumberSymbolsList)
            this.subListMaybeSame(
                from,
                to,
                () -> this.replaceDecimalNumberSymbols(
                    this.list.subList(
                        from,
                        to
                    )
                )
            );
    }

    private DecimalNumberSymbolsList replaceDecimalNumberSymbols(final List<DecimalNumberSymbols> decimalNumberSymbolss) {
        return decimalNumberSymbolss.isEmpty() ?
            EMPTY :
            new DecimalNumberSymbolsList(decimalNumberSymbolss);
    }

    @Override
    public void elementCheck(final DecimalNumberSymbols decimalNumberSymbols) {
        // null is allowed
    }

    private final List<DecimalNumberSymbols> list;

    // HasCsvStringList.................................................................................................

    @Override
    public CsvStringList csvStringList() {
        return CsvStringList.makeCsvStringList(
            this,
            (final DecimalNumberSymbols decimalNumberSymbols) -> null != decimalNumberSymbols ?
                decimalNumberSymbols.csvStringList()
                    .text() :
                ""
        ).setAllLineBreaks();
    }

    // HasTsvStringList.................................................................................................

    @Override
    public TsvStringList tsvStringList() {
        return TsvStringList.makeTsvStringList(
            this,
            (final DecimalNumberSymbols decimalNumberSymbols) -> null != decimalNumberSymbols ?
                decimalNumberSymbols.tsvStringList()
                    .text() :
                ""
        ).setAllLineBreaks();
    }

    // HasCsvStringListPipeStringListSemiColonStringListTsvStringList...................................................

    @Override
    public <T extends DelimiterStringList<T>> T toDelimiterStringList(final DelimiterSeparatedValuesKind<T> delimiterSeparatedValuesKind) {
        Objects.requireNonNull(delimiterSeparatedValuesKind, "delimiterSeparatedValuesKind");

        final T list = (T) delimiterSeparatedValuesKind.empty()
            .setElements(
                this.stream()
                    .map(
                        (final DecimalNumberSymbols symbols) -> null == symbols ?
                            "" :
                            symbols.toDelimiterStringList(delimiterSeparatedValuesKind)
                                .text()
                    ).collect(Collectors.toList())
            );
        return list.setAllLineBreaks();
    }
}
